package in.thinktek.aayaa.ui.activity.chat;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_RESUME;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.CHAT_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GIF_LIST_OF_GIFS;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_CHAT_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_CANCEL_APPLICATION;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_MESSAGE_CHAT_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_MUTE_CHAT_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;
import static in.thinktek.aayaa.tools.General.addGifBarEmoji;
import static in.thinktek.aayaa.tools.General.getCurrentTimeStamp;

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
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.transition.Fade;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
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
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.Query;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lsjwzh.widget.materialloadingprogressbar.CircleProgressBar;
import com.wang.avi.AVLoadingIndicatorView;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.GalleryAdapter;
import in.thinktek.aayaa.adapter.GifEmotionsAdapter;
import in.thinktek.aayaa.adapter.GifHolderAdapter;
import in.thinktek.aayaa.model.GifEmotionsModel;
import in.thinktek.aayaa.model.Image;
import in.thinktek.aayaa.model.ListOfGifsModel;
import in.thinktek.aayaa.model.ListOfGifsObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.DrawableProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.tools.emoji.Emojicon;
import in.thinktek.aayaa.tools.emoji.EmojiconEditText;
import in.thinktek.aayaa.tools.emoji.EmojiconGridView;
import in.thinktek.aayaa.tools.emoji.EmojiconsPopup;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;
import in.thinktek.aayaa.ui.activity.viewpager.CandidateProfileActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

public class VacanciesChatActivity extends AppCompatActivity {

    public static final String TAG = VacanciesChatActivity.class.getSimpleName();

    private RecyclerView mMessages, recyclerViewBottomBar;
    private LinearLayoutManager mManager;
    private RecyclerView.LayoutManager layoutManagerBottomBar;
    private RecyclerView recyclerViewGifList;
    private FirebaseRecyclerAdapter<Chat, ChatHolder> firebaseRecyclerAdapter;
    private String selfUserId, userLastSeen = "";
    private SharedPreferences sharedPreferences;
    private String chatMsgType;
    private String chatUserImageLinkSharedPreference;
    private String chatId;
    private String chatMessageCreatedAt;
    private static String today;
    private AVLoadingIndicatorView aviIndicator;
    private static CoordinatorLayout coordinatorLayout;
    static Snackbar snackbar;
    private Toolbar toolbar;
    private AppBarLayout appBarLayout;
    private TextView textViewAppTitle;
    private boolean pendingIntroAnimation;
    private RelativeLayout rootView, relativeLayoutIsTyping;
    private TextView textViewIsTyping, textViewAppSubTitle;
    private GifEmotionsAdapter gifEmotionsAdapter;
    private ArrayList<GifEmotionsModel> gifEmotionsModelArrayList;
    private CircleProgressBar circleProgressBar;
    private FloatingActionButton fabMute;

    private CardView cardViewBottom, cardViewPinned, cardViewBottomBar;
    CircleImageView circleImageViewChatImage;
    private String userName, chatTitle, chatImage, chatUserSubAccountType, squareImageLink = "", dateCreated = "";
    private Context context;
    private ImageButton imageButtonSend, imageButtonEmoji, imageButtonGif, imageButtonAttach, buttonPinned;
    boolean imageButtonSendSelected, imageButtonEmojiSelected, imageButtonGifSelected, imageButtonAttachSelected = false;
    private EmojiconEditText inputMessage;
    private LinearLayout linearLayoutPinned, linearLayoutBottomBar;
    private View viewChatInfo;
    private boolean chatInfoClosed = true, hasGifButton = true;


    protected static final int REQUEST_STORAGE_READ_ACCESS_PERMISSION = 101;

    private static final int REQUEST_SELECT_PICTURE = 0x01;
    private static final int REQUEST_PICTURE_SELECTED = 2;

    private AlertDialog mAlertDialog;
    private NavigationView navigationViewRight;

    long isTypingCount = 0, isClosed = 0, isMute = 0;
    boolean isTypingSet = false;
    String typingUserName, chatDescription, chatRoom, chatSubTitle;

    private DrawerLayout drawerLayout;
    private SquareLayout squareLayoutImage;
    private ImageView imageViewVacancyImage;
    private TextInputLayout textInputLayoutTitle, textInputLayoutDescription;
    private EditText editTextTitle, editTextDescription;
    private TextView textViewSubject;
    private Button buttonCloseChat;
    private int hasSquareImage = 0, vacancyMessageListId = 0;
    private ProgressDialog progressDialog;
    ListOfGifsObjectModel listOfGifsObjectModel;
    List<ListOfGifsModel> listOfListOfGifsModel;
    ListOfGifsModel listOfGifsModel;
    String url = URL_API + GIF_LIST_OF_GIFS;
    private RelativeLayout headerGifList;
    private ImageView imageViewGifImage;
    int isCandidate,vacancySchoolId = 0,candidateUserId = 0,candidateJobProfileId = 0,candidateHasResume = 0,vacancyId = 0;
    String vacancyType = "default",subjectTitle = "",candidateResumeLink = "";

    private AyaRealtimeNode mRef,databaseReferenceVacancyRoot,databaseReferenceVacancy;
    private AyaRealtimeNode mChatRef, mBodyRef, mIsTypingRef, mTypingCountRef;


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
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);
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

        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        setContentView(R.layout.activity_vacancies_chat);

        vacancyType = getIntent().getStringExtra("vacancy_type");
        vacancyId = getIntent().getIntExtra("vacancy_id", 0);
        subjectTitle = getIntent().getStringExtra("subject_title");
        chatRoom = getIntent().getStringExtra("room");
        vacancyMessageListId = getIntent().getIntExtra("vacancy_message_list_id", 0);
        isCandidate = getIntent().getIntExtra("is_candidate", 0);
        isClosed = getIntent().getIntExtra("is_closed", 0);
        isMute = getIntent().getIntExtra("is_mute", 0);
        chatImage = getIntent().getStringExtra("chat_image");
        chatUserSubAccountType = getIntent().getStringExtra("chatUserSubAccountType");
        dateCreated = getIntent().getStringExtra("date_created");
        chatTitle = getIntent().getStringExtra("chat_title");
        chatSubTitle = getIntent().getStringExtra("chat_sub_title");
        chatDescription = getIntent().getStringExtra("chat_description");
        userLastSeen = getIntent().getStringExtra("user_last_seen");
        if(isCandidate > 0){
            hasSquareImage = getIntent().getIntExtra("has_square_image", 0);
            squareImageLink = getIntent().getStringExtra("square_image_link");
        }else{
            candidateUserId = getIntent().getIntExtra("candidate_user_id", 0);
            candidateJobProfileId = getIntent().getIntExtra("candidate_job_profile_id", 0);
            candidateHasResume = getIntent().getIntExtra("candidate_has_resume", 0);
            candidateResumeLink = getIntent().getStringExtra("candidate_resume_link");
            hasSquareImage = 0;
            squareImageLink = "";
        }

        databaseReferenceVacancyRoot = FirebaseRealtimeAdapter.getReference().child("vacancy").child("chat");
        if(vacancyType.equalsIgnoreCase("default")){
            finish();
        }else if (vacancyId == 0){
            finish();
        } else{
            vacancySchoolId = getIntent().getIntExtra("vacancy_school_id", 0);
            switch(vacancyType){
                case "prime_student":
                case "prime_guardian":
                case "prime_school":{
                    databaseReferenceVacancy = databaseReferenceVacancyRoot.child(("school_id_")+String.valueOf(vacancySchoolId)).child(vacancyType).child(("vacancy_id_") + String.valueOf(vacancyId));
                }break;

                case "guest_school":{
                    databaseReferenceVacancy = databaseReferenceVacancyRoot.child(vacancyType).child(("guest_school_id_")+String.valueOf(vacancySchoolId)).child(("vacancy_id_") + String.valueOf(vacancyId));
                }break;

                case "guest_parent":{
                    databaseReferenceVacancy = databaseReferenceVacancyRoot.child(vacancyType).child(("vacancy_id_") + String.valueOf(vacancyId));
                }break;

                default:{
                    finish();
                }break;
            }
        }

        mRef = databaseReferenceVacancy.child(chatRoom);
        mChatRef = mRef.child("chat");
        mBodyRef = mRef.child("body");
        mIsTypingRef = mBodyRef.child("is_typing");
        mTypingCountRef = mIsTypingRef.child("typing_count");

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("guest")){
            selfUserId = sharedPreferences.getString("user_id", "0");
        }else{
            selfUserId = USER_ACCOUNT_TYPE + "_" + String.valueOf(USER_ACCOUNT_ID);
        }

        userName = General.getAccountLoadingUserName(USER_SUB_ACCOUNT_TYPE, this);
        chatUserImageLinkSharedPreference = General.getAccountLoadingImage(USER_SUB_ACCOUNT_TYPE, this);

        coordinatorLayout = findViewById(R.id.root_layout);
        appBarLayout = findViewById(R.id.app_bar_layout);
        toolbar = findViewById(R.id.toolbar);
        textViewAppTitle = findViewById(R.id.text_view_chat_title);
        textViewAppSubTitle = findViewById(R.id.text_view_chat_status);

        relativeLayoutIsTyping = findViewById(R.id.relative_layout_is_typing);

        textViewIsTyping = findViewById(R.id.text_view_is_typing);
        textViewIsTyping.setTypeface(mTypefaceSubHeading);
        textViewIsTyping.setTextColor(ContextCompat.getColor(this, R.color.ColorWhite));

        aviIndicator = findViewById(R.id.av_indicator);
        fabMute = findViewById(R.id.fab_mute);

        circleImageViewChatImage = findViewById(R.id.image_view_chat_pic);

        rootView = findViewById(R.id.root_view);
        context = this;

        cardViewBottom = findViewById(R.id.card_view_bottom);
        cardViewPinned = findViewById(R.id.card_view_pinned);
        cardViewBottomBar = findViewById(R.id.card_view_bottom_bar);

        imageButtonSend = findViewById(R.id.btn_send);
        imageButtonEmoji = findViewById(R.id.btn_emoji);
        imageButtonGif = findViewById(R.id.btn_gif);
        imageButtonAttach = findViewById(R.id.btn_attach);
        buttonPinned = findViewById(R.id.btn_pinned);

        inputMessage = findViewById(R.id.message);

        viewChatInfo = findViewById(R.id.view_chat_indicator);
        linearLayoutPinned = findViewById(R.id.linear_layout_pinned);
        linearLayoutBottomBar = findViewById(R.id.linear_layout_bottom_bar);

        AnimationHelper.collapse(linearLayoutPinned);
        AnimationHelper.collapse(linearLayoutBottomBar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationViewRight = findViewById(R.id.nav_view_right);
        circleProgressBar = findViewById(R.id.progress_loading);
        recyclerViewGifList = findViewById(R.id.recycler_view_gif_list);
        headerGifList = findViewById(R.id.header_gif_list);
        imageViewGifImage = findViewById(R.id.gif_image);

        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED, findViewById(R.id.nav_view_right));

        drawerLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableChatRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableChatRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewVacancyImage = findViewById(R.id.image_view_image);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);
        textViewSubject = findViewById(R.id.text_view_subject);
        buttonCloseChat = findViewById(R.id.button_close_chat);

        if (hasGifButton) {
            imageButtonGif.setVisibility(View.VISIBLE);
        } else {
            imageButtonGif.setVisibility(View.GONE);
        }

        // Give the topmost view of your activity layout hierarchy. This will be used to measure soft keyboard height
        final EmojiconsPopup popup = new EmojiconsPopup(coordinatorLayout, this);

        imageButtonSend.setImageDrawable(ContextCompat.getDrawable(this, DrawableProvider.ChatSendUnSelected(USER_SUB_ACCOUNT_TYPE)));
        imageButtonEmoji.setImageDrawable(ContextCompat.getDrawable(this, DrawableProvider.EmojiUnSelected(USER_SUB_ACCOUNT_TYPE)));
        imageButtonGif.setImageDrawable(ContextCompat.getDrawable(this, DrawableProvider.GifUnSelected(USER_SUB_ACCOUNT_TYPE)));
        imageButtonAttach.setImageDrawable(ContextCompat.getDrawable(this, DrawableProvider.AttachFileUnSelected(USER_SUB_ACCOUNT_TYPE)));

        imageButtonAttach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!imageButtonAttachSelected) {
                    imageButtonAttachSelected = true;
                    imageButtonAttach.setImageDrawable(ContextCompat.getDrawable(view.getContext(), DrawableProvider.AttachFileSelected(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    imageButtonAttachSelected = false;
                    imageButtonAttach.setImageDrawable(ContextCompat.getDrawable(view.getContext(), DrawableProvider.AttachFileUnSelected(USER_SUB_ACCOUNT_TYPE)));
                }
                AnimationHelper.collapse(linearLayoutBottomBar);
                AnimationHelper.collapse(linearLayoutPinned);
                pickFromGallery();
            }
        });

        imageButtonGif.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!imageButtonGifSelected) {
                    imageButtonGifSelected = true;
                    imageButtonGif.setImageDrawable(ContextCompat.getDrawable(view.getContext(), DrawableProvider.GifSelected(USER_SUB_ACCOUNT_TYPE)));
                    AnimationHelper.expand(linearLayoutBottomBar);
                    AnimationHelper.collapse(linearLayoutPinned);
                } else {
                    imageButtonGifSelected = false;
                    imageButtonGif.setImageDrawable(ContextCompat.getDrawable(view.getContext(), DrawableProvider.GifUnSelected(USER_SUB_ACCOUNT_TYPE)));
                    AnimationHelper.collapse(linearLayoutBottomBar);
                    AnimationHelper.collapse(linearLayoutPinned);
                }
            }
        });

        viewChatInfo.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(chatUserSubAccountType)));

        inputMessage.setTypeface(mTypefaceSubHeading);

        buttonPinned.setImageDrawable(ContextCompat.getDrawable(this, ColorProvider.DrawableChevronDownProvider()));
        buttonPinned.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (chatInfoClosed) {
                    buttonPinned.setImageDrawable(ContextCompat.getDrawable(view.getContext(), ColorProvider.DrawableChevronUpProvider()));// R.drawable.chevron_double_up
                    chatInfoClosed = false;
                    AnimationHelper.expand(linearLayoutPinned);
                    AnimationHelper.collapse(linearLayoutBottomBar);
                } else {
                    buttonPinned.setImageDrawable(ContextCompat.getDrawable(view.getContext(), ColorProvider.DrawableChevronDownProvider()));
                    chatInfoClosed = true;
                    AnimationHelper.collapse(linearLayoutPinned);
                    AnimationHelper.collapse(linearLayoutBottomBar);
                }
            }
        });

        fabMute.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                fabMute.setEnabled(false);
                String url = URL_API + VACANCY_MUTE_CHAT_VACANCY;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            if (response != null && !response.isEmpty()) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;

                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if(error){
                                    setSnackbar(errorMessage, "alert");
                                }else{
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        Log.d(TAG, "Response CHAT_MUTE_CHAT " + response);
                                        if(isMute > 0){
                                            isMute = 0;
                                            setSnackbar("Chat un-muted!", "confirm");
                                        }else{
                                            isMute = 1;
                                            setSnackbar("Chat muted!", "confirm");
                                        }
                                        setViews(view.getContext());
                                    }else{
                                        setSnackbar(errorMessage, "alert");
                                    }
                                }
                            }
                            fabMute.setEnabled(true);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse VACANCY_MUTE_CHAT_VACANCY " + error.toString());
                            error.printStackTrace();
                            if(isMute > 0){
                                setSnackbar("Error while trying to mute chat!", "alert");
                            }else{
                                setSnackbar("Error while trying to unmute chat!", "alert");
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

                            params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                            Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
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
                            if (response != null && !response.isEmpty()) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;

                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if(error){
                                    setSnackbar(errorMessage, "alert");
                                }else{
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        Log.d(TAG, "Response CHAT_MUTE_CHAT " + response);
                                        if(isMute > 0){
                                            isMute = 0;
                                            setSnackbar("Chat un-muted!", "confirm");
                                        }else{
                                            isMute = 1;
                                            setSnackbar("Chat muted!", "confirm");
                                        }
                                        setViews(view.getContext());
                                    }else{
                                        setSnackbar(errorMessage, "alert");
                                    }
                                }
                            }
                            fabMute.setEnabled(true);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse VACANCY_MUTE_CHAT_VACANCY " + error.toString());
                            error.printStackTrace();
                            if(isMute > 0){
                                setSnackbar("Error while trying to mute chat!", "alert");
                            }else{
                                setSnackbar("Error while trying to unmute chat!", "alert");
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

                            params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                            Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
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
        });

        inputMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                Log.w(TAG, "here in beforeTextChanged CharSequence is " + String.valueOf(s) + " start " + String.valueOf(start) + " after " + String.valueOf(after));

                if (after > 0) {

                    Log.w(TAG, "here in beforeTextChanged after true");

                    imageButtonSendSelected = true;
                    imageButtonSend.setImageDrawable(ContextCompat.getDrawable(context, DrawableProvider.ChatSendSelected(USER_SUB_ACCOUNT_TYPE)));

                    if (isTypingSet) {
                        Log.w(TAG, "here in beforeTextChanged isTypingSet true");
                    } else {
                        Log.w(TAG, "here in beforeTextChanged isTypingSet false");
                        mIsTypingRef.child("typing_count").setValue(isTypingCount + 1);
                        if (isTypingCount > 1) {
                            Log.w(TAG, "here in beforeTextChanged isTypingCount true");
                            String usersWhoAreTyping = typingUserName + "," + userName;
                            Log.w(TAG, "here in usersWhoAreTyping " + usersWhoAreTyping);
                            mIsTypingRef.child("user_name").setValue(usersWhoAreTyping);
                        } else {
                            Log.w(TAG, "here in beforeTextChanged isTypingCount false");
                            mIsTypingRef.child("user_name").setValue(userName);
                        }
                        mIsTypingRef.child("user_account_type").setValue(USER_SUB_ACCOUNT_TYPE);
                        isTypingSet = true;
                    }
                } else {
                    Log.w(TAG, "here in beforeTextChanged after false");
                    isTypingSet = false;
                    if (isTypingCount > 1) {
                        String replacement = userName + ",";
                        String newTypingUsers = typingUserName.replace(replacement, "");
                        mIsTypingRef.child("user_name").setValue(newTypingUsers);
                        replacement = "," + userName;
                        newTypingUsers = typingUserName.replace(replacement, "");
                        mIsTypingRef.child("user_name").setValue(newTypingUsers);
                    }
                    mIsTypingRef.child("typing_count").setValue(isTypingCount - 1);
                    imageButtonSendSelected = false;
                    imageButtonSend.setImageDrawable(ContextCompat.getDrawable(context, DrawableProvider.ChatSendUnSelected(USER_SUB_ACCOUNT_TYPE)));

                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.w(TAG, "here in onTextChanged CharSequence is " + String.valueOf(s) + " start " + String.valueOf(start) + " before " + String.valueOf(before));
            }

            @Override
            public void afterTextChanged(Editable s) {
                Log.w(TAG, "here in afterTextChanged Editable is " + String.valueOf(s));
            }
        });

        inputMessage.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if (b) {
                    Log.w(TAG, "inputMessage.setOnFocusChangeListener onFocusChange 1a");
                    imageButtonSendSelected = true;
                    imageButtonSend.setImageDrawable(ContextCompat.getDrawable(context, DrawableProvider.ChatSendSelected(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    Log.w(TAG, "inputMessage.setOnFocusChangeListener onFocusChange 2a");

                }
            }
        });

        mIsTypingRef.addValueEventListener(new ValueEventListener() {   //   original = mIsTypingRef  -- mTypingCountRef
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.child("typing_count").getValue() != null) {
                    isTypingCount = (long) dataSnapshot.child("typing_count").getValue();
                } else {
                    isTypingCount = 0;
                    mIsTypingRef.child("typing_count").setValue(isTypingCount);
                }

                Log.w(TAG, "isTypingCount value " + String.valueOf(isTypingCount));


                if (isTypingCount < 0) {
                    isTypingCount = 0;
                    mIsTypingRef.child("typing_count").setValue(isTypingCount);
                }

                typingUserName = dataSnapshot.child("user_name").getValue(String.class);

                Log.w(TAG, "typingUserName value " + String.valueOf(typingUserName));

                String typingUserAccountType = dataSnapshot.child("user_account_type").getValue(String.class);

                if (isTypingCount == 1) {
                    fabMute.setVisibility(View.GONE);
                    relativeLayoutIsTyping.setVisibility(View.VISIBLE);
                    textViewIsTyping.setVisibility(View.VISIBLE);
                    aviIndicator.setVisibility(View.VISIBLE);

                    textViewIsTyping.setText(typingUserName);
                    textViewIsTyping.setTypeface(mTypefaceSubHeading);
                    if (typingUserAccountType == null || typingUserAccountType.equalsIgnoreCase("")) {
                        typingUserAccountType = chatUserSubAccountType;
                    }
                    aviIndicator.setIndicatorColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(typingUserAccountType)));
                    textViewIsTyping.setBackground(ContextCompat.getDrawable(context, CircleProvider.BubbleTyping(typingUserAccountType)));

                } else if (isTypingCount > 1) {
                    fabMute.setVisibility(View.GONE);
                    relativeLayoutIsTyping.setVisibility(View.VISIBLE);
                    textViewIsTyping.setVisibility(View.VISIBLE);
                    aviIndicator.setVisibility(View.VISIBLE);

                    textViewIsTyping.setText(String.valueOf(String.valueOf(isTypingCount) + " - " + typingUserName));
                    textViewIsTyping.setTypeface(mTypefaceSubHeading);
                    if (typingUserAccountType == null || typingUserAccountType.equalsIgnoreCase("")) {
                        typingUserAccountType = chatUserSubAccountType;
                    }
                    aviIndicator.setIndicatorColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(typingUserAccountType)));
                    textViewIsTyping.setBackground(ContextCompat.getDrawable(context, CircleProvider.BubbleTyping(typingUserAccountType)));
                } else {
                    fabMute.setVisibility(View.VISIBLE);
                    relativeLayoutIsTyping.setVisibility(GONE);
                    textViewIsTyping.setVisibility(GONE);
                    aviIndicator.setVisibility(GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Failed to read value
                Log.w(TAG, "Failed to read value.", databaseError.toException());
            }
        });

        //Will automatically set size according to the soft keyboard size
        popup.setSizeForSoftKeyboard();
        //If the emoji popup is dismissed, change emojiButton to smiley icon
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                changeEmojiKeyboardIcon(imageButtonEmoji, R.drawable.ic_emoji_people_light_normal_grey_800_24dp);
            }
        });

        //If the text keyboard closes, also dismiss the emoji popup
        popup.setOnSoftKeyboardOpenCloseListener(new EmojiconsPopup.OnSoftKeyboardOpenCloseListener() {
            @Override
            public void onKeyboardOpen(int keyBoardHeight) {
            }

            @Override
            public void onKeyboardClose() {
                if (popup.isShowing())
                    popup.dismiss();
            }
        });

        //On emoji clicked, add it to edittext
        popup.setOnEmojiconClickedListener(new EmojiconGridView.OnEmojiconClickedListener() {

            @Override
            public void onEmojiconClicked(Emojicon emojicon) {
                if (inputMessage == null || emojicon == null) {
                    return;
                }

                int start = inputMessage.getSelectionStart();
                int end = inputMessage.getSelectionEnd();
                if (start < 0) {
                    inputMessage.append(emojicon.getEmoji());
                } else {
                    inputMessage.getText().replace(Math.min(start, end),
                            Math.max(start, end), emojicon.getEmoji(), 0,
                            emojicon.getEmoji().length());
                }
            }
        });

        //On backspace clicked, emulate the KEYCODE_DEL key event
        popup.setOnEmojiconBackspaceClickedListener(new EmojiconsPopup.OnEmojiconBackspaceClickedListener() {

            @Override
            public void onEmojiconBackspaceClicked(View v) {
                KeyEvent event = new KeyEvent(
                        0, 0, 0, KeyEvent.KEYCODE_DEL, 0, 0, 0, 0, KeyEvent.KEYCODE_ENDCALL);
                inputMessage.dispatchKeyEvent(event);
            }
        });

        // To toggle between text keyboard and emoji keyboard keyboard(Popup)
        imageButtonEmoji.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                //If popup is not showing => emoji keyboard is not visible, we need to show it
                if (!popup.isShowing()) {
                    //If keyboard is visible, simply show the emoji popup
                    if (popup.isKeyBoardOpen()) {
                        popup.showAtBottom();
                        changeEmojiKeyboardIcon(imageButtonEmoji, R.drawable.ic_keyboard_grey_800_24dp);
                    }
                    //else, open the text keyboard first and immediately after that show the emoji popup
                    else {
                        inputMessage.setFocusableInTouchMode(true);
                        inputMessage.requestFocus();
                        popup.showAtBottomPending();
                        final InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        inputMethodManager.showSoftInput(inputMessage, InputMethodManager.SHOW_IMPLICIT);
                        changeEmojiKeyboardIcon(imageButtonEmoji, R.drawable.ic_keyboard_grey_800_24dp);
                    }
                }

                //If popup is showing, simply dismiss it to show the undelying text keyboard
                else {
                    popup.dismiss();
                }

                if (!imageButtonEmojiSelected) {
                    AnimationHelper.collapse(linearLayoutBottomBar);
                    AnimationHelper.collapse(linearLayoutPinned);
                    imageButtonEmojiSelected = true;
                    imageButtonEmoji.setImageDrawable(ContextCompat.getDrawable(v.getContext(), 
                            DrawableProvider.EmojiSelected(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    AnimationHelper.collapse(linearLayoutBottomBar);
                    AnimationHelper.collapse(linearLayoutPinned);
                    imageButtonEmojiSelected = false;
                    imageButtonEmoji.setImageDrawable(ContextCompat.getDrawable(v.getContext(), 
                            DrawableProvider.EmojiUnSelected(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        });


        textViewAppTitle.setText(chatTitle);
        textViewAppTitle.setTypeface(mTypefaceHeading);
        textViewAppTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        if(isCandidate > 0){
            textViewAppSubTitle.setText(subjectTitle);
            textViewAppSubTitle.setTypeface(mTypefaceSubHeading);
            textViewAppSubTitle.setTextColor(ContextCompat.getColor(this, 
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        }else{
            textViewAppSubTitle.setText(userLastSeen);
            textViewAppSubTitle.setTypeface(mTypefaceSubHeading);
            textViewAppSubTitle.setTextColor(ContextCompat.getColor(this, 
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this, 
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, 
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, 
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));

        imageButtonSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (inputMessage.getText().length() > 0) {
                    final String chatMessage = inputMessage.getText().toString();
                    Context context = v.getContext();
                    chatMsgType = "text";
                    chatId = mChatRef.push().getKey();
                    sendChatMessage(chatId, chatMessage, chatMsgType, context);
                    inputMessage.setText("");
                } else {
                    setSnackbar("Please enter a message", "confirm");
                    cardViewBottom.setVisibility(View.INVISIBLE);
                    showCardViewBottom();
                }
            }
        });

        mMessages = findViewById(R.id.messagesList);

        recyclerViewBottomBar = findViewById(R.id.recycler_view_bottom_bar);
        gifEmotionsModelArrayList = new ArrayList<>();
        gifEmotionsAdapter = new GifEmotionsAdapter(getApplicationContext(), gifEmotionsModelArrayList);

        layoutManagerBottomBar = new GridLayoutManager(getApplicationContext(), 10);
        recyclerViewBottomBar.setLayoutManager(layoutManagerBottomBar);
        recyclerViewBottomBar.setItemAnimator(new DefaultItemAnimator());
        recyclerViewBottomBar.setAdapter(gifEmotionsAdapter);

        mManager = new LinearLayoutManager(this);
        mManager.setReverseLayout(false);
        mMessages.setHasFixedSize(false);
        mMessages.setLayoutManager(mManager);

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setUpToolBar();
        setupGifEmotionImages();

        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // TODO Auto-generated method stub
                Rect r = new Rect();
                coordinatorLayout.getWindowVisibleDisplayFrame(r);

                int screenHeight = coordinatorLayout.getRootView().getHeight();
                int heightDifference = screenHeight - (r.bottom - r.top);

                // Log.d(TAG, "Keyboard Size: " + heightDifference);
                // Log.d(TAG, "coordinatorLayout screenHeight: " + screenHeight);

                //boolean visible = heightDiff > screenHeight / 3;

                ViewGroup.LayoutParams params = linearLayoutBottomBar.getLayoutParams();
                // Changes the height and width to the specified *pixels*
                params.height = screenHeight / 4;
                params.width = params.MATCH_PARENT;

                linearLayoutBottomBar.setLayoutParams(params);
            }
        });

        setViews(this);

        iAmInThisChat(this);
    }

    private void sendChatMessage(String chatId, final String chatMessage, final String chatMsgType, final Context context){
        Map<String, Object> map2 = new HashMap<String, Object>();
        map2.put("chatId", chatId);
        map2.put("chatMessage", chatMessage);
        map2.put("chatMessageType", chatMsgType);
        map2.put("chatUserId", selfUserId);
        map2.put("chatUserName", userName);
        map2.put("chatUserImageLink", chatUserImageLinkSharedPreference);
        map2.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
        map2.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

        mChatRef.push().setValue(map2, new AyaRealtimeNode.CompletionListener() {
            @Override
            public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                if (databaseError != null) {
                    Log.e(TAG, "Failed to write message", databaseError.toException());
                }
                Log.d(TAG, "Message Written");

                final String messageFirebaseId = reference.getKey();

                String url = URL_API + VACANCY_MESSAGE_CHAT_VACANCY;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response VACANCY_MESSAGE_CHAT_VACANCY " + response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse VACANCY_MESSAGE_CHAT_VACANCY " + error.toString());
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

                            params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                            params.put("message_firebase_id", messageFirebaseId);
                            params.put("message", chatMessage);
                            params.put("message_type", chatMsgType);

                            Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
                            Log.d(TAG, "message_firebase_id " + messageFirebaseId);
                            Log.d(TAG, "message " + chatMessage);
                            Log.d(TAG, "message_type " + chatMsgType);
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
                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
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
                            Log.d(TAG, "Response VACANCY_MESSAGE_CHAT_VACANCY " + response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse VACANCY_MESSAGE_CHAT_VACANCY " + error.toString());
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

                            params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                            params.put("message_firebase_id", messageFirebaseId);
                            params.put("message", chatMessage);
                            params.put("message_type", chatMsgType);

                            Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
                            Log.d(TAG, "message_firebase_id " + messageFirebaseId);
                            Log.d(TAG, "message " + chatMessage);
                            Log.d(TAG, "message_type " + chatMsgType);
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
                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                                /* Restart app maybe */
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                }
            }
        });
    }

    private void iAmInThisChat(Context context) {
        String url = URL_API + VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE " + response);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "onErrorResponse VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE " + error.toString());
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

                    params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                    Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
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
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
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
                    Log.d(TAG, "Response VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE " + response);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "onErrorResponse VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE " + error.toString());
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

                    params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                    Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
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
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void setViews(final Context context) {
        if(isMute > 0){
            AnimationHelper.collapse(cardViewBottom);
            fabMute.setImageResource(R.drawable.ic_volume_off_white_24dp);
        }else{
            AnimationHelper.expand(cardViewBottom);
            fabMute.setImageResource(R.drawable.ic_volume_up_white_24dp);
        }

        textViewSubject.setText(subjectTitle);
        textViewSubject.setTextColor(ContextCompat.getColor(textViewSubject.getContext(), R.color.ColorWhite));
        textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewSubject.setBackground(ContextCompat.getDrawable(context, R.drawable.rounded_urgency_level_moderate));

        cardViewPinned.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(isCandidate > 0){
            textInputLayoutTitle.setHint("Vacancy title");
            textInputLayoutTitle.setTypeface(mTypefaceHeading);

            textInputLayoutDescription.setHint("Vacancy description");
            textInputLayoutDescription.setTypeface(mTypefaceHeading);

            if (!chatSubTitle.equalsIgnoreCase("")) {
                editTextTitle.setText(chatSubTitle);
            }

            if (!chatDescription.equalsIgnoreCase("")) {
                editTextDescription.setText(chatDescription);
            }
        }else{
            textInputLayoutTitle.setHint("Candidate name");
            textInputLayoutTitle.setTypeface(mTypefaceHeading);

            textInputLayoutDescription.setHint("Bio");
            textInputLayoutDescription.setTypeface(mTypefaceHeading);

            if (!chatTitle.equalsIgnoreCase("")) {
                editTextTitle.setText(chatTitle);
            }

            if (!chatDescription.equalsIgnoreCase("")) {
                editTextDescription.setText(chatDescription);
            }
        }

        textInputLayoutTitle.setEnabled(false);
        textInputLayoutDescription.setEnabled(false);

        editTextTitle.setEnabled(false);
        editTextDescription.setEnabled(false);

        editTextTitle.setTextColor(ContextCompat.getColor(editTextTitle.getContext(), ColorProvider.ColorPrimaryText()));
        editTextDescription.setTextColor(ContextCompat.getColor(editTextDescription.getContext(), ColorProvider.ColorPrimaryText()));

        editTextTitle.setTypeface(mTypefaceHeading);
        editTextDescription.setTypeface(mTypefaceHeading);

        if (hasSquareImage > 0) {
            squareLayoutImage.setVisibility(View.VISIBLE);
            imageViewVacancyImage.setVisibility(View.VISIBLE);
            if (squareImageLink != null) {
                if (squareImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(squareImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewVacancyImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(squareImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewVacancyImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewVacancyImage.getContext()).clear(
                        imageViewVacancyImage.getRootView());
                // remove the placeholder (optional); read comments below
                squareLayoutImage.setVisibility(GONE);
                imageViewVacancyImage.setVisibility(GONE);
            }

            imageViewVacancyImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Bundle bundle = new Bundle();
                    bundle.putSerializable("image", squareImageLink);
                    bundle.putString("name", chatSubTitle);
                    bundle.putString("date", dateCreated);

                    VacanciesChatActivity myActivity = (VacanciesChatActivity) view.getContext();

                    FragmentTransaction ft = myActivity.getSupportFragmentManager().beginTransaction();
                    SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                    newFragment.setArguments(bundle);
                    newFragment.show(ft, "slideshow");
                }
            });
        } else {
            squareLayoutImage.setVisibility(GONE);
            imageViewVacancyImage.setVisibility(GONE);
        }

        if (isClosed > 0) {
            cardViewBottom.setVisibility(GONE);
            buttonCloseChat.setText("CLOSED");
            buttonCloseChat.setEnabled(false);
            buttonCloseChat.setTypeface(mTypefaceHeading);
            buttonCloseChat.setBackgroundColor(ContextCompat.getColor(context, R.color.ColorRed));
        } else {
            cardViewBottom.setVisibility(View.VISIBLE);
            buttonCloseChat.setEnabled(true);
            buttonCloseChat.setTypeface(mTypefaceHeading);
            buttonCloseChat.setBackgroundColor(ContextCompat.getColor(context, R.color.MainColorPrimary));
            if(isCandidate > 0){
                buttonCloseChat.setText("CANCEL VACANCY APPLICATION");
                buttonCloseChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "in onClick buttonCloseChat CANCEL VACANCY APPLICATION");
                        if (vacancyMessageListId != 0) {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(VacanciesChatActivity.this);
                                progressDialog.setMessage("Cancelling ....");
                                progressDialog.setTitle("Cancel vacancy application");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                String url = URL_API + VACANCY_CANCEL_APPLICATION;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response VACANCY_CANCEL_APPLICATION " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            ResponseObjectModel responseObjectModel;

                                            if (response != null && !response.isEmpty()) {
                                                responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                if (error) {
                                                    progressDialog.dismiss();
                                                    setSnackbar("Unable to cancel vacancy application. Please try again", "info");
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        progressDialog.dismiss();
                                                        setSnackbar("Vacancy application cancelled !", "confirm");
                                                        finish();
                                                    }else{
                                                        progressDialog.dismiss();
                                                        setSnackbar("Unable to cancel vacancy application. Please try again", "info");
                                                    }
                                                }
                                            } else {
                                                progressDialog.dismiss();
                                                setSnackbar("Unable to cancel vacancy application. Please try again", "info");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to cancel vacancy application. Please try again", "info");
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

                                            params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                                            Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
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
                                    MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                                }else{
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response VACANCY_CANCEL_APPLICATION " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            ResponseObjectModel responseObjectModel;

                                            if (response != null && !response.isEmpty()) {
                                                responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                if (error) {
                                                    progressDialog.dismiss();
                                                    setSnackbar("Unable to cancel vacancy application. Please try again", "info");
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        progressDialog.dismiss();
                                                        setSnackbar("Vacancy application cancelled !", "confirm");
                                                        finish();
                                                    }else{
                                                        progressDialog.dismiss();
                                                        setSnackbar("Unable to cancel vacancy application. Please try again", "info");
                                                    }
                                                }
                                            } else {
                                                progressDialog.dismiss();
                                                setSnackbar("Unable to cancel vacancy application. Please try again", "info");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to cancel vacancy application. Please try again", "info");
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

                                            params.put("vacancy_message_list_id", String.valueOf(vacancyMessageListId));
                                            Log.d(TAG, "vacancy_message_list_id " + String.valueOf(vacancyMessageListId));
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
                                    MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                                }
                            } else {
                                noInternetError();
                            }
                        } else {
                            finish();
                        }
                    }
                });
            }else{
                buttonCloseChat.setText("VIEW PROFILE");
                buttonCloseChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        CANDIDATE_JOB_PROFILE_ID = candidateJobProfileId;
                        CANDIDATE_HAS_RESUME = candidateHasResume;
                        CANDIDATE_RESUME_LINK = candidateResumeLink;
                        CANDIDATE_USER_ID = candidateUserId;
                        CANDIDATE_HAS_JOB_PROFILE = 1;
                        Intent intentCandidateProfileActivity = new Intent(view.getContext(), CandidateProfileActivity.class);
                        intentCandidateProfileActivity.putExtra("activity_title",chatTitle);
                        startActivity(intentCandidateProfileActivity);
                    }
                });
            }
        }
    }

    private void setGifDrawerRecyclerView(final Context context, int image, final String gifCategoryId) {
        headerGifList.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
        imageViewGifImage.setImageResource(image);
        drawerLayout.openDrawer(navigationViewRight);

        circleProgressBar.setVisibility(View.VISIBLE);
        circleProgressBar.setColorSchemeResources(R.color.GuestColorAccent);

        final ArrayList<Image> images = new ArrayList<>();
        final GifHolderAdapter gifHolderAdapter = new GifHolderAdapter(getApplicationContext(), images);

        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(getApplicationContext(), 2);
        recyclerViewGifList.setMotionEventSplittingEnabled(false);/*TODO Test*/
        recyclerViewGifList.setLayoutManager(mLayoutManager);
        recyclerViewGifList.setItemAnimator(new DefaultItemAnimator());
        recyclerViewGifList.setAdapter(gifHolderAdapter);

        recyclerViewGifList.addOnItemTouchListener(new GalleryAdapter.RecyclerTouchListener(getApplicationContext(), recyclerViewGifList,
                new GalleryAdapter.ClickListener() {
                    @Override
                    public void onClick(View view, int position) {
                        listOfGifsModel = listOfListOfGifsModel.get(position);
                        String gifImageLink = listOfGifsModel.getGifLink();

                        Log.d(TAG, "In recyclerViewGifList.addOnItemTouchListener ");

                        Context currentContext = view.getContext();
                        chatMsgType = "gif";
                        chatId = mChatRef.push().getKey();
                        Log.d(TAG, "Upload path " + gifImageLink);

                        sendChatMessage(chatId,gifImageLink,chatMsgType,currentContext);
                        drawerLayout.closeDrawer(navigationViewRight);
                    }

                    @Override
                    public void onLongClick(View view, int position) {

                    }
                }));

        if (!gifCategoryId.equalsIgnoreCase("")) {
            boolean isOnline;
            isOnline = General.isOnline();
            if (isOnline) {
                final String key = "jsonGifListOfGifs" + USER_ID + USER_SUB_ACCOUNT_TYPE + GIF_LIST_OF_GIFS + gifCategoryId;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response GIF_LIST_OF_GIFS " + response);

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error;
                            if (response != null && !response.isEmpty()) {
                                General.saveResponse(response, key, context);
                                if(listOfGifsObjectModel != null){
                                    listOfGifsObjectModel = null;
                                }

                                listOfGifsObjectModel = mGson.fromJson(response, ListOfGifsObjectModel.class);
                                error = listOfGifsObjectModel.isError();
                                if (error) {
                                    circleProgressBar.setVisibility(View.GONE);
                                    drawerLayout.closeDrawer(navigationViewRight);
                                    setSnackbar("Unable to get list of gifs. Please try again", "info");
                                } else {
                                    circleProgressBar.setVisibility(View.GONE);
                                    if(listOfListOfGifsModel != null){
                                        listOfListOfGifsModel.clear();
                                    }

                                    listOfListOfGifsModel = listOfGifsObjectModel.getListOfGifsModels();
                                    if (listOfListOfGifsModel != null) {
                                        int listSize = listOfListOfGifsModel.size();
                                        if (listSize > 0) {
                                            for (int i = 0; i < listSize; i++) {
                                                listOfGifsModel = listOfListOfGifsModel.get(i);
                                                Image image = new Image();
                                                image.setMedium(listOfGifsModel.getGifLink());
                                                images.add(image);
                                            }
                                            gifHolderAdapter.notifyDataSetChanged();
                                        } else {
                                            drawerLayout.closeDrawer(navigationViewRight);
                                            setSnackbar("Unable to get list of gifs. Please try again", "info");
                                        }
                                    } else {
                                        drawerLayout.closeDrawer(navigationViewRight);
                                        setSnackbar("Unable to get list of gifs. Please try again", "info");
                                    }
                                }
                            } else {
                                circleProgressBar.setVisibility(View.GONE);
                                drawerLayout.closeDrawer(navigationViewRight);
                                setSnackbar("Unable to get list of gifs. Please try again", "info");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            circleProgressBar.setVisibility(View.GONE);
                            drawerLayout.closeDrawer(navigationViewRight);
                            setSnackbar("Unable to get list of gifs. Please try again", "info");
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

                            params.put("gif_category_id", gifCategoryId);
                            Log.d(TAG, "gif_category_id " + gifCategoryId);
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

                    MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response GIF_LIST_OF_GIFS " + response);

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error;
                            if (response != null && !response.isEmpty()) {
                                General.saveResponse(response, key, context);
                                if(listOfGifsObjectModel != null){
                                    listOfGifsObjectModel = null;
                                }

                                listOfGifsObjectModel = mGson.fromJson(response, ListOfGifsObjectModel.class);
                                error = listOfGifsObjectModel.isError();
                                if (error) {
                                    circleProgressBar.setVisibility(View.GONE);
                                    drawerLayout.closeDrawer(navigationViewRight);
                                    setSnackbar("Unable to get list of gifs. Please try again", "info");
                                } else {
                                    circleProgressBar.setVisibility(View.GONE);
                                    if(listOfListOfGifsModel != null){
                                        listOfListOfGifsModel.clear();
                                    }

                                    listOfListOfGifsModel = listOfGifsObjectModel.getListOfGifsModels();
                                    if (listOfListOfGifsModel != null) {
                                        int listSize = listOfListOfGifsModel.size();
                                        if (listSize > 0) {
                                            for (int i = 0; i < listSize; i++) {
                                                listOfGifsModel = listOfListOfGifsModel.get(i);
                                                Image image = new Image();
                                                image.setMedium(listOfGifsModel.getGifLink());
                                                images.add(image);
                                            }
                                            gifHolderAdapter.notifyDataSetChanged();
                                        } else {
                                            drawerLayout.closeDrawer(navigationViewRight);
                                            setSnackbar("Unable to get list of gifs. Please try again", "info");
                                        }
                                    } else {
                                        drawerLayout.closeDrawer(navigationViewRight);
                                        setSnackbar("Unable to get list of gifs. Please try again", "info");
                                    }
                                }
                            } else {
                                circleProgressBar.setVisibility(View.GONE);
                                drawerLayout.closeDrawer(navigationViewRight);
                                setSnackbar("Unable to get list of gifs. Please try again", "info");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            circleProgressBar.setVisibility(View.GONE);
                            drawerLayout.closeDrawer(navigationViewRight);
                            setSnackbar("Unable to get list of gifs. Please try again", "info");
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

                            params.put("gif_category_id", gifCategoryId);
                            Log.d(TAG, "gif_category_id " + gifCategoryId);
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

                    MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                }
            } else {
                noInternetError();
                circleProgressBar.setVisibility(View.GONE);
                drawerLayout.closeDrawer(navigationViewRight);
            }
        } else {
            /*Gif not selected*/
            circleProgressBar.setVisibility(View.GONE);
            drawerLayout.closeDrawer(navigationViewRight);
            setSnackbar("Gif category not selected. Please try again", "info");
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    public void setupGifEmotionImages() {
        gifEmotionsModelArrayList.clear();
        gifEmotionsModelArrayList = addGifBarEmoji(gifEmotionsModelArrayList);
        gifEmotionsAdapter.notifyDataSetChanged();

        recyclerViewBottomBar.addOnItemTouchListener(new GifEmotionsAdapter.RecyclerTouchListener(getApplicationContext(),
                recyclerViewBottomBar, new GifEmotionsAdapter.ClickListener() {
            @Override
            public void onClick(View view, int position) {
                GifEmotionsModel gifEmotionsModelArrayListDefault = gifEmotionsModelArrayList.get(position);
                String gifEmotionalId = gifEmotionsModelArrayListDefault.getGifEmotionId();
                int image = gifEmotionsModelArrayListDefault.getImage();
                /*setSnackbar("Gif id is " + gifEmotionalId, "info");*/
                setGifDrawerRecyclerView(view.getContext(), image, gifEmotionalId);

                AnimationHelper.collapse(linearLayoutBottomBar);
                AnimationHelper.collapse(linearLayoutPinned);
            }

            @Override
            public void onLongClick(View view, int position) {

            }
        }));
    }

    private void showCardViewBottom() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                cardViewBottom.setVisibility(View.VISIBLE);
            }
        }, 600);
    }

    public static void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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
                snackbar = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                snackbar = Snackbar.make(coordinatorLayout, "Message unpinned", Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbar).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        attachRecyclerViewAdapter();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (firebaseRecyclerAdapter != null) {
            firebaseRecyclerAdapter.cleanup();
        }
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isTypingCount = 0;
        mIsTypingRef.child("typing_count").setValue(isTypingCount);
    }

    private void attachRecyclerViewAdapter() {
        Log.d(TAG, "In attachRecyclerViewAdapter");
        Query lastFifty = mChatRef.limitToLast(300);
        if (lastFifty == null) {
            return;
        }
        firebaseRecyclerAdapter = new FirebaseRecyclerAdapter<Chat, ChatHolder>(
                Chat.class, R.layout.chat_message, ChatHolder.class, lastFifty) {

            @Override
            public void populateViewHolder(ChatHolder chatView, Chat chat, int position) {

                String chatUserName = chat.getChatUserName();   // set this in the map
                String chatMsg = chat.getChatMsg();
                String chatUserId = chat.getChatUserId();
                String chatId = chat.getChatId();
                String chatMessageType = chat.getChatMessageType();
                String chatUserImageLink = chat.getChatUserImageLink();
                String chatUserSubAccountType = chat.getChatUserSubAccountType();
                chatMessageCreatedAt = unixTime(chat.getChatMessageCreatedAt());
                Context chatViewContext = chatView.itemView.getContext();

                if (chat.getChatUserId().equals(selfUserId)) {
                    chatView.setIsSender(true);
                    chatView.setChatSelf(chatViewContext, chatUserName, chatMsg, chatUserId, chatId,
                            chatMessageType, chatUserImageLink, chatUserSubAccountType, chatMessageCreatedAt);
                } else {
                    chatView.setIsSender(false);
                    chatView.setChatOther(chatViewContext, chatUserName, chatMsg, chatUserId, chatId,
                            chatMessageType, chatUserImageLink, chatUserSubAccountType, chatMessageCreatedAt);
                }
            }
        };

        // Scroll to bottom on new messages
        firebaseRecyclerAdapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {

                /// SMOOTH SCROLL DISABLED
                // mManager.smoothScrollToPosition(mMessages, null, firebaseRecyclerAdapter.getItemCount());

                //  setSnackbar(String.valueOf(firebaseRecyclerAdapter.getItemCount() + " messages"),"info");

                // TODO: 24-02-2017 add animations for chat recycler view

                mManager.scrollToPosition(firebaseRecyclerAdapter.getItemCount() - 1);
                /*

                if(firebaseRecyclerAdapter.getItemCount() > 1) {
                    mManager.scrollToPosition(firebaseRecyclerAdapter.getItemCount() - 1);
                }else{
                    mManager.smoothScrollToPosition(mMessages, null, firebaseRecyclerAdapter.getItemCount());
                }
                */
            }
        });

        mMessages.setAdapter(firebaseRecyclerAdapter);
    }

    private String unixTime(long time) {
        Date date = new Date(time); // *1000 is to convert seconds to milliseconds
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); // the format of your date   "yyyy-MM-dd HH:mm:ss z"
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata")); // give a timezone reference for formating (see comment at the bottom
        String formattedDate = sdf.format(date);
        return formattedDate;
    }

    public static class Chat implements Serializable {

        public String chatUserName;   // set this in the map
        public String chatMessage;
        public String chatUserId;
        public String chatId;
        public String chatMessageType;
        public String chatUserImageLink;
        public String chatUserSubAccountType;
        public Long chatMessageCreatedAt;


        public Chat() {
        }

        public Chat(String chatUserName, String chatUserId, String chatMessage, String chatId,
                    String chatMessageType, String chatUserImageLink, String chatUserSubAccountType,
                    Long chatMessageCreatedAt) {
            this.chatUserName = chatUserName;
            this.chatMessage = chatMessage;
            this.chatUserId = chatUserId;

            this.chatId = chatId;
            this.chatMessageType = chatMessageType;
            this.chatUserImageLink = chatUserImageLink;
            this.chatUserSubAccountType = chatUserSubAccountType;
            this.chatMessageCreatedAt = chatMessageCreatedAt;
        }

        private String getChatUserName() {
            return chatUserName;
        }

        private String getChatUserId() {
            return chatUserId;
        }

        private String getChatMsg() {
            return chatMessage;
        }

        private String getChatId() {
            return chatId;
        }

        private String getChatMessageType() {
            return chatMessageType;
        }

        private String getChatUserImageLink() {
            return chatUserImageLink;
        }

        private String getChatUserSubAccountType() {
            return chatUserSubAccountType;
        }

        private Long getChatMessageCreatedAt() {
            return chatMessageCreatedAt;
        }
    }

    public static class ChatHolder extends RecyclerView.ViewHolder {
        View mView;

        public ChatHolder(View itemView) {
            super(itemView);
            mView = itemView;
        }

        public void setIsSender(Boolean isSender) {
            RelativeLayout rootLayoutSelf, rootLayoutOther;

            rootLayoutSelf = mView.findViewById(R.id.root_layout_self);
            rootLayoutOther = mView.findViewById(R.id.root_layout_other);

            if (isSender) {
                rootLayoutSelf.setVisibility(View.VISIBLE);
                rootLayoutOther.setVisibility(GONE);
            } else {
                rootLayoutSelf.setVisibility(GONE);
                rootLayoutOther.setVisibility(View.VISIBLE);
            }
        }

        public void setChatSelf(Context chatViewContext, String chatUserName, String chatMsg, String chatUserId, String chatId, String chatMessageType, String chatUserImageLink, String chatUserSubAccountType, String chatMessageCreatedAt) {
            ImageView imageViewImageSelf, imageViewGifSelf;
            imageViewImageSelf = mView.findViewById(R.id.image_view_image_self);
            imageViewGifSelf = mView.findViewById(R.id.image_view_gif_self);

            CardView cardViewTypeImageSelf, cardViewTypeGifSelf;
            cardViewTypeImageSelf = mView.findViewById(R.id.card_view_type_image_self);
            cardViewTypeGifSelf =  mView.findViewById(R.id.card_view_type_gif_self);

            RelativeLayout relativeLayoutMessageTypeTextSelf, relativeLayoutMessageTypeImageSelf, relativeLayoutMessageTypeGifSelf;
            relativeLayoutMessageTypeTextSelf =  mView.findViewById(R.id.relative_layout_message_type_text_self);
            relativeLayoutMessageTypeImageSelf = mView.findViewById(R.id.relative_layout_message_type_image_self);
            relativeLayoutMessageTypeGifSelf = mView.findViewById(R.id.relative_layout_message_type_gif_self);

            /*relativeLayoutMessageTypeTextSelf.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(final View view) {
                    setSnackbar("Message Pinned", "undo");
                    //view.setBackground(ContextCompat.getDrawable(view.getContext(),CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            //     view.setBackground(null);
                        }
                    }, 400);
                    return true;
                }
            });

            relativeLayoutMessageTypeImageSelf.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    setSnackbar("Message Pinned", "undo");
                    return true;
                }
            });

            relativeLayoutMessageTypeGifSelf.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    setSnackbar("Message Pinned", "undo");
                    return true;
                }
            });*/

            TextView messageTypeTextSelf, timestampTypeTextSelf, timestampTypeImageSelf, timestampTypeGifSelf;
            messageTypeTextSelf = (TextView) mView.findViewById(R.id.message_type_text_self);
            timestampTypeTextSelf = (TextView) mView.findViewById(R.id.timestamp_type_text_self);
            timestampTypeImageSelf = (TextView) mView.findViewById(R.id.timestamp_type_image_self);
            timestampTypeGifSelf = (TextView) mView.findViewById(R.id.timestamp_type_gif_self);

            timestampTypeTextSelf.setTextColor(ContextCompat.getColor(chatViewContext, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
            timestampTypeImageSelf.setTextColor(ContextCompat.getColor(chatViewContext, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
            timestampTypeGifSelf.setTextColor(ContextCompat.getColor(chatViewContext, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

            switch (chatMessageType) {
                case "text": {
                    relativeLayoutMessageTypeTextSelf.setVisibility(View.VISIBLE);
                    relativeLayoutMessageTypeImageSelf.setVisibility(GONE);
                    relativeLayoutMessageTypeGifSelf.setVisibility(GONE);

                    messageTypeTextSelf.setText(chatMsg);
                    messageTypeTextSelf.setBackground(ContextCompat.getDrawable(mView.getContext(), CircleProvider.BubbleChat(chatUserSubAccountType)));
                    messageTypeTextSelf.setTypeface(mTypefaceSubHeading);
                    timestampTypeTextSelf.setText(getTimeStamp(chatMessageCreatedAt));
                    timestampTypeTextSelf.setTypeface(mTypefaceSubHeading);
                }
                break;

                case "gif": {
                    relativeLayoutMessageTypeTextSelf.setVisibility(GONE);
                    relativeLayoutMessageTypeImageSelf.setVisibility(GONE);
                    relativeLayoutMessageTypeGifSelf.setVisibility(View.VISIBLE);

                    timestampTypeGifSelf.setText(getTimeStamp(chatMessageCreatedAt));
                    timestampTypeGifSelf.setTypeface(mTypefaceSubHeading);

                    cardViewTypeGifSelf.setCardBackgroundColor(ContextCompat.getColor(mView.getContext(), ColorProvider.ColorPrimary(chatUserSubAccountType)));
                    String gifLink = chatMsg;
                    if (imageViewGifSelf != null) {
                        if (gifLink != null) {
                            if (gifLink.endsWith("gif")) {
                                Glide.with(imageViewGifSelf.getContext())
                                        .load(gifLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.gif_loading)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewGifSelf);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(gifLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.gif_loading)
                                                .fitCenter())
                                        .into(imageViewGifSelf);
                            }
                        } else {
                            Glide.with(imageViewGifSelf.getContext()).clear(
                                    imageViewGifSelf.getRootView());
                            imageViewGifSelf.setImageResource(R.mipmap.ic_launcher);
                        }
                    }
                }
                break;

                case "image": {
                    relativeLayoutMessageTypeTextSelf.setVisibility(GONE);
                    relativeLayoutMessageTypeImageSelf.setVisibility(View.VISIBLE);
                    relativeLayoutMessageTypeGifSelf.setVisibility(GONE);

                    timestampTypeImageSelf.setText(getTimeStamp(chatMessageCreatedAt));
                    timestampTypeImageSelf.setTypeface(mTypefaceSubHeading);

                    cardViewTypeImageSelf.setCardBackgroundColor(ContextCompat.getColor(mView.getContext(), ColorProvider.ColorPrimary(chatUserSubAccountType)));
                    String imageLink = chatMsg;

                    final String tempSelfImageLink = imageLink;
                    final String tempSelfChatUserName = chatUserName;
                    final String tempSelfTimeStamp = getTimeStamp(chatMessageCreatedAt);

                    if (imageViewImageSelf != null) {
                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(mView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.gif_loading)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewImageSelf);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.gif_loading)
                                                .fitCenter())
                                        .into(imageViewImageSelf);
                            }
                        } else {
                            Glide.with(imageViewImageSelf.getContext()).clear(
                                    imageViewImageSelf.getRootView());
                            imageViewImageSelf.setImageResource(R.mipmap.ic_launcher);
                        }
                    }


                    if (imageViewImageSelf != null) {
                        imageViewImageSelf.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Bundle bundle = new Bundle();
                                bundle.putSerializable("image", tempSelfImageLink);
                                bundle.putString("name", tempSelfChatUserName);
                                bundle.putString("date", tempSelfTimeStamp);

                                VacanciesChatActivity myActivity = (VacanciesChatActivity) view.getContext();

                                FragmentTransaction ft = myActivity.getSupportFragmentManager().beginTransaction();
                                SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                                newFragment.setArguments(bundle);
                                newFragment.show(ft, "slideshow");
                            }
                        });
                    }

                }
                break;
            }

        }

        public void setChatOther(Context chatViewContext, String chatUserName,
                                 String chatMsg, String chatUserId,
                                 String chatId, String chatMessageType,
                                 String chatUserImageLink, String chatUserSubAccountType,
                                 String chatMessageCreatedAt) {

            ImageView imageViewImageOther, imageViewGifOther;
            imageViewImageOther = (ImageView) mView.findViewById(R.id.image_view_image_other);
            imageViewGifOther = (ImageView) mView.findViewById(R.id.image_view_gif_other);

            CardView cardViewTypeImageOther, cardViewTypeGifOther;
            cardViewTypeImageOther = (CardView) mView.findViewById(R.id.card_view_type_image_other);
            cardViewTypeGifOther = (CardView) mView.findViewById(R.id.card_view_type_gif_other);

            RelativeLayout relativeLayoutMessageTypeTextOther, relativeLayoutMessageTypeImageOther, relativeLayoutMessageTypeGifOther;
            relativeLayoutMessageTypeTextOther = (RelativeLayout) mView.findViewById(R.id.relative_layout_message_type_text_other);
            relativeLayoutMessageTypeImageOther = (RelativeLayout) mView.findViewById(R.id.relative_layout_message_type_image_other);
            relativeLayoutMessageTypeGifOther = (RelativeLayout) mView.findViewById(R.id.relative_layout_message_type_gif_other);

            /*relativeLayoutMessageTypeTextOther.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    setSnackbar("Message Pinned", "undo");
                    return true;
                }
            });

            relativeLayoutMessageTypeImageOther.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    setSnackbar("Message Pinned", "undo");
                    return true;
                }
            });

            relativeLayoutMessageTypeGifOther.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    setSnackbar("Message Pinned", "undo");
                    return true;
                }
            });*/

            CircleImageView imageViewUserPicTypeTextOther, imageViewUserPicTypeImageOther, imageViewUserPicTypeGifOther;
            imageViewUserPicTypeTextOther = mView.findViewById(R.id.image_view_user_pic_type_text_other);
            imageViewUserPicTypeImageOther = mView.findViewById(R.id.image_view_user_pic_type_image_other);
            imageViewUserPicTypeGifOther = mView.findViewById(R.id.image_view_user_pic_type_gif_other);

            final String tempChatUserSubAccountType = chatUserSubAccountType;
            final String tempChatUserImageLink = chatUserImageLink;
            final String tempTempChatUserName = chatUserName;

            imageViewUserPicTypeTextOther.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    /*Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("user_name", tempTempChatUserName);
                    launchNewIntent.putExtra("user_profile_image", tempChatUserImageLink);
                    launchNewIntent.putExtra("user_status", "UK: Brexit is the stupidest, most self-destructive act a country could undertake.\n" +
                            "USA: Hold my beer.");
                    launchNewIntent.putExtra("user_sub_account_type", tempChatUserSubAccountType);
                    launchNewIntent.putExtra("user_profile_image_rectangle", "http://i.imgur.com/MF5EpbN.jpg");
                    view.getContext().startActivity(launchNewIntent);*/
                }
            });

            imageViewUserPicTypeImageOther.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    /*Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("user_name", tempTempChatUserName);
                    launchNewIntent.putExtra("user_profile_image", tempChatUserImageLink);
                    launchNewIntent.putExtra("user_status", "UK: Brexit is the stupidest, most self-destructive act a country could undertake.\n" +
                            "USA: Hold my beer.");
                    launchNewIntent.putExtra("user_sub_account_type", tempChatUserSubAccountType);
                    launchNewIntent.putExtra("user_profile_image_rectangle", "http://i.imgur.com/MF5EpbN.jpg");
                    view.getContext().startActivity(launchNewIntent);*/
                }
            });

            imageViewUserPicTypeGifOther.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    /*Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("user_name", tempTempChatUserName);
                    launchNewIntent.putExtra("user_profile_image", tempChatUserImageLink);
                    launchNewIntent.putExtra("user_status", "UK: Brexit is the stupidest, most self-destructive act a country could undertake.\n" +
                            "USA: Hold my beer.");
                    launchNewIntent.putExtra("user_sub_account_type", tempChatUserSubAccountType);
                    launchNewIntent.putExtra("user_profile_image_rectangle", "http://i.imgur.com/MF5EpbN.jpg");
                    view.getContext().startActivity(launchNewIntent);*/
                }
            });

            TextView messageTypeTextOther, timestampTypeTextOther, timestampTypeImageOther, timestampTypeGifOther;
            messageTypeTextOther = mView.findViewById(R.id.message_type_text_other);
            timestampTypeTextOther = mView.findViewById(R.id.timestamp_type_text_other);
            timestampTypeImageOther = mView.findViewById(R.id.timestamp_type_image_other);
            timestampTypeGifOther = mView.findViewById(R.id.timestamp_type_gif_other);

            timestampTypeTextOther.setTextColor(ContextCompat.getColor(chatViewContext, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
            timestampTypeImageOther.setTextColor(ContextCompat.getColor(chatViewContext, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
            timestampTypeGifOther.setTextColor(ContextCompat.getColor(chatViewContext, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

            switch (chatMessageType) {
                case "text": {
                    relativeLayoutMessageTypeTextOther.setVisibility(View.VISIBLE);
                    relativeLayoutMessageTypeImageOther.setVisibility(GONE);
                    relativeLayoutMessageTypeGifOther.setVisibility(GONE);

                    messageTypeTextOther.setText(chatMsg);
                    messageTypeTextOther.setBackground(ContextCompat.getDrawable(mView.getContext(), CircleProvider.BubbleChat(chatUserSubAccountType)));
                    messageTypeTextOther.setTypeface(mTypefaceSubHeading);

                    timestampTypeTextOther.setText(chatUserName + " at " + getTimeStamp(chatMessageCreatedAt));
                    timestampTypeTextOther.setTypeface(mTypefaceSubHeading);

                    String imageLink = chatUserImageLink;
                    if (imageViewUserPicTypeTextOther != null) {
                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(mView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewUserPicTypeTextOther);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewUserPicTypeTextOther);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(imageViewUserPicTypeTextOther.getContext()).clear(
                                    imageViewUserPicTypeTextOther.getRootView());
                            // remove the placeholder (optional); read comments below
                            imageViewUserPicTypeTextOther.setImageResource(R.mipmap.ic_launcher);
                        }
                        imageViewUserPicTypeTextOther.setBorderColor(ContextCompat.getColor(itemView.getContext(),
                                ColorProvider.ColorPrimary(chatUserSubAccountType)));
                        imageViewUserPicTypeTextOther.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    }
                }
                break;

                case "gif": {
                    relativeLayoutMessageTypeTextOther.setVisibility(GONE);
                    relativeLayoutMessageTypeImageOther.setVisibility(GONE);
                    relativeLayoutMessageTypeGifOther.setVisibility(View.VISIBLE);

                    timestampTypeGifOther.setText(chatUserName + " at " + getTimeStamp(chatMessageCreatedAt));
                    timestampTypeGifOther.setTypeface(mTypefaceSubHeading);

                    cardViewTypeGifOther.setCardBackgroundColor(ContextCompat.getColor(mView.getContext(), ColorProvider.ColorPrimary(chatUserSubAccountType)));
                    String gifLink = chatMsg;
                    if (imageViewGifOther != null) {
                        if (gifLink != null) {
                            if (gifLink.endsWith("gif")) {
                                Glide.with(imageViewGifOther.getContext())
                                        .load(gifLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewGifOther);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(gifLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewGifOther);
                            }
                        } else {
                            Glide.with(imageViewGifOther.getContext()).clear(
                                    imageViewGifOther.getRootView());
                            imageViewGifOther.setImageResource(R.mipmap.ic_launcher);
                        }
                    }

                    String imageLink = chatUserImageLink;
                    if (imageViewUserPicTypeGifOther != null) {
                        if (imageLink != null) {
                            if (imageLink.endsWith("gif")) {
                                Glide.with(mView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewUserPicTypeGifOther);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewUserPicTypeGifOther);
                            }
                        } else {
                            Glide.with(imageViewUserPicTypeGifOther.getContext()).clear(
                                    imageViewUserPicTypeGifOther.getRootView());
                            imageViewUserPicTypeGifOther.setImageResource(R.mipmap.ic_launcher);
                        }
                        imageViewUserPicTypeGifOther.setBorderColor(ContextCompat.getColor(itemView.getContext(),
                                ColorProvider.ColorPrimary(chatUserSubAccountType)));
                        imageViewUserPicTypeGifOther.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    }
                }
                break;

                case "image": {
                    relativeLayoutMessageTypeTextOther.setVisibility(GONE);
                    relativeLayoutMessageTypeImageOther.setVisibility(View.VISIBLE);
                    relativeLayoutMessageTypeGifOther.setVisibility(GONE);

                    timestampTypeImageOther.setText(chatUserName + " at " + getTimeStamp(chatMessageCreatedAt));
                    timestampTypeImageOther.setTypeface(mTypefaceSubHeading);

                    final String tempTimeStamp = getTimeStamp(chatMessageCreatedAt);
                    final String tempChatUserName = chatUserName;

                    cardViewTypeImageOther.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), ColorProvider.ColorPrimary(chatUserSubAccountType)));

                    String imageLink = chatMsg;
                    final String tempImageLink = imageLink;

                    if (imageViewImageOther != null) {
                        if (imageLink != null) {
                            if (imageLink.endsWith("gif")) {
                                Glide.with(mView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewImageOther);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewImageOther);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(imageViewImageOther.getContext()).clear(
                                    imageViewImageOther.getRootView());
                            // remove the placeholder (optional); read comments below
                            imageViewImageOther.setImageResource(R.mipmap.ic_launcher);
                        }

                        imageViewImageOther.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Bundle bundle = new Bundle();
                                bundle.putSerializable("image", tempImageLink);
                                bundle.putString("name", tempChatUserName);
                                bundle.putString("date", tempTimeStamp);

                                VacanciesChatActivity myActivity = (VacanciesChatActivity) view.getContext();

                                FragmentTransaction ft = myActivity.getSupportFragmentManager().beginTransaction();
                                SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                                newFragment.setArguments(bundle);
                                newFragment.show(ft, "slideshow");
                            }
                        });
                    }

                    String userImageLink = chatUserImageLink;
                    if (imageViewUserPicTypeImageOther != null) {
                        if (userImageLink != null) {
                            if (userImageLink.endsWith("gif")) {
                                Glide.with(mView.getContext())
                                        .load(userImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewUserPicTypeImageOther);
                            } else {
                                Glide.with(mView.getContext())
                                        .asBitmap()
                                        .load(userImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewUserPicTypeImageOther);  // -KUwVRV-3rOtAJ1DkrLx
                            }
                        } else {
                            Glide.with(imageViewUserPicTypeImageOther.getContext()).clear(
                                    imageViewUserPicTypeImageOther.getRootView());
                            imageViewUserPicTypeImageOther.setImageResource(R.mipmap.ic_launcher);
                        }
                        imageViewUserPicTypeImageOther.setBorderColor(ContextCompat.getColor(itemView.getContext(),
                                ColorProvider.ColorPrimary(chatUserSubAccountType)));
                        imageViewUserPicTypeImageOther.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    }
                }
                break;
            }
        }
    }

    public static String getTimeStamp(String dateStr) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timestamp = "";

        Calendar calendar = Calendar.getInstance();
        today = String.valueOf(calendar.get(Calendar.DAY_OF_MONTH));
        today = today.length() < 2 ? "0" + today : today;

        try {
            Date date = format.parse(dateStr);
            SimpleDateFormat todayFormat = new SimpleDateFormat("dd");
            String dateToday = todayFormat.format(date);
            format = dateToday.equals(today) ? new SimpleDateFormat("hh:mm a") : new SimpleDateFormat("dd LLL, hh:mm a");
            String date1 = format.format(date);
            timestamp = date1.toString();
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return timestamp;
    }

    private void changeEmojiKeyboardIcon(ImageView iconToBeChanged, int drawableResourceId) {
        iconToBeChanged.setImageResource(drawableResourceId);
    }

    private void startIntroAnimation() {

        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewAppTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewAppTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void setUpToolBar() {
        if (chatImage == null) {
            chatImage = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
        }

        if (chatImage != null) {
            if (chatImage.endsWith("gif")) {
                Glide.with(this)
                        .load(chatImage)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .fitCenter())
                        .into(circleImageViewChatImage);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(chatImage)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(circleImageViewChatImage);
            }
        } else {
            Glide.with(circleImageViewChatImage.getContext()).clear(
                    circleImageViewChatImage.getRootView());
            circleImageViewChatImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }
        circleImageViewChatImage.setBorderColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(chatUserSubAccountType)));
        circleImageViewChatImage.setBorderWidth(CIRCLE_STROKE_MEDIUM);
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
                            ActivityCompat.requestPermissions(VacanciesChatActivity.this,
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
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");

        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");

            if (requestCode == REQUEST_SELECT_PICTURE) {
                final Uri selectedUri = data.getData();
                if (selectedUri != null) {
                    startCropActivity(data.getData());
                } else {
                    setSnackbar("Error occurred while selecting image. Please try again", "alert");
                }
            } else if (requestCode == UCrop.REQUEST_CROP) {
                handleCropResult(data);
            } else if (requestCode == REQUEST_PICTURE_SELECTED) {
                Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                String filePath = data.getStringExtra("file_path");
                chatMsgType = "image";
                chatId = mChatRef.push().getKey();
                Log.d(TAG, "Upload path " + filePath);

                sendChatMessage(chatId,filePath,chatMsgType,this);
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
            case REQUEST_STORAGE_READ_ACCESS_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    pickFromGallery();
                }
                break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void pickFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SELECT_PICTURE);
        }
    }

    private void startCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_CHAT_CROPPED_IMAGE_NAME + "_" + getCurrentTimeStamp();
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));
        uCrop.useSourceImageAspectRatio();

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(CHAT_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(true);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.ColorText));
        uCrop.withOptions(options);
        uCrop.start(VacanciesChatActivity.this);
    }

    private void handleCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String fileName = "vacancy_image_" + String.valueOf(vacancyMessageListId) + "_userId_" + String.valueOf(USER_ID) +
                    "_userSubAccountType_" + USER_SUB_ACCOUNT_TYPE + "_fileId_" + mChatRef.push().getKey() + ".jpg";
            Intent intent = new Intent(VacanciesChatActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "VacanciesChatActivity");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_PICTURE_SELECTED);
        } else {
            setSnackbar("Error occurred while cropping image. Please try again", "alert");
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
            setSnackbar("Error occurred while cropping image. Please try again", "alert");
        } else {
            setSnackbar("Error occurred while cropping image. Please try again", "alert");
        }
    }
}
