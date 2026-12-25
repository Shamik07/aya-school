package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.APP_VERSION;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.HAS_RESUME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.LAST_USER_ACCOUNT_SUB_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.OTP_VERIFIED;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.REGISTRATION_STAGE_1;
import static in.thinktek.aayaa.tools.AppConstants.RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_NAME;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.OptionalPendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.snackbar.Snackbar;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wang.avi.AVLoadingIndicatorView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import in.thinktek.aayaa.BuildConfig;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.demo.DemoSessionBootstrap;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountExStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuardian;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuest;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountMain;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountPrincipal;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountSchoolAdmin;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStaff;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTeacher;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTrustee;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountsModel;
import in.thinktek.aayaa.model.lists.registration.RegistrationBasicModel;
import in.thinktek.aayaa.model.lists.registration.RegistrationPrimeAccountsModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.DrawableProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.xintro.XintroActivityBuilder;
import in.thinktek.aayaa.tools.xintro.XintroFragmentBuilder;
import in.thinktek.aayaa.tools.xintro.imageloaders.GlideImageLoader;
import in.thinktek.aayaa.tools.xintro.imageloaders.ImageLoader;
import in.thinktek.aayaa.tools.xintro.introduction.entities.IntroFragmentModel;
import in.thinktek.aayaa.tools.xintro.transformers.RotatingTransformer;
import timber.log.Timber;

// This class is used to login the user.
public class LoginActivity extends AppCompatActivity implements
        GoogleApiClient.OnConnectionFailedListener,
        View.OnClickListener {

    private static final String TAG = LoginActivity.class.getSimpleName();
    private static final int RC_SIGN_IN = 9001;

    private GoogleApiClient googleApiClient;
    private ProgressDialog mProgressDialog;

    SignInButton btnSignIn;
    private CoordinatorLayout rootLayout;
    private Snackbar snackbar;
    SharedPreferences sharedPreferences;
    Boolean performLogout = false, switchAccounts = false;
    Boolean firstRun;
    private ImageView imageViewAppLogo;
    private final ViewPager.PageTransformer mPageTransformer = new RotatingTransformer(130);
    private final ImageLoader mImageLoader = new GlideImageLoader();
    private ImageView imageViewBackgroundImage;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private static final String key = "registerStage1";
    private final int updateFrequency = 300000; // 5 mins
    String url = URL_API + REGISTRATION_STAGE_1;
    String profileId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

         /*
        if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES)
            Timber.tag(TAG).d( "Night mode is On");

        //setTheme(R.style.FullscreenTheme);

        View decorView = getWindow().getDecorView();
        // Hide the status bar.
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);
        // Remember that you should never show the action bar if the
        // status bar is hidden, so hide that too if necessary.


        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        */

        setContentView(R.layout.activity_login);

        if (DemoSessionBootstrap.handleDebugIntentIfPresent(this, getIntent())) {
            return;
        }

        Timber.tag(TAG).d( "In Create Event");

        rootLayout = findViewById(R.id.root_layout);
        avLoadingIndicatorView = findViewById(R.id.avi);
        imageViewAppLogo = findViewById(R.id.image_view_app_logo);
        imageViewBackgroundImage = findViewById(R.id.image_view_background_image);

        avLoadingIndicatorView.setVisibility(View.GONE);
        avLoadingIndicatorView.setIndicator(LOADING_INDICATOR_TYPE);

        /// Background Image

        //setBackground();


        // [START configure_signin]
        // Configure sign-in to request the user's ID, email address, and basic
        // profile. ID and basic profile are included in DEFAULT_SIGN_IN.
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        // [END configure_signin]

        // Initializing google plus api client
        // [START build_client]
        // Build a GoogleApiClient with access to the Google Sign-In API and the
        // options specified by gso.
        googleApiClient = new GoogleApiClient.Builder(this)
                .enableAutoManage(this /* FragmentActivity */, this /* OnConnectionFailedListener */)
                .addApi(Auth.GOOGLE_SIGN_IN_API, gso)
                .addApi(LocationServices.API)
                .build();
        // [END build_client]

        // [START customize_button]
        // Customize sign-in button. The sign-in button can be displayed in
        // multiple sizes and color schemes. It can also be contextually
        // rendered based on the requested scopes. For example. a red button may
        // be displayed when Google+ scopes are requested, but a white button
        // may be displayed when only basic profile is requested. Try adding the
        // Scopes.PLUS_LOGIN scope to the GoogleSignInOptions to see the
        // difference.
        btnSignIn = findViewById(R.id.sign_in_button);
        if (btnSignIn != null) {
            Timber.tag(TAG).d("In SignInButton attached View");
            //btnSignIn.setSize(SignInButton.SIZE_STANDARD);
            btnSignIn.setSize(SignInButton.SIZE_WIDE);
        }
        if (btnSignIn != null) {
            Timber.tag(TAG).d( "In SignInButton set Scopes");
            btnSignIn.setScopes(gso.getScopeArray());
        }
        if (btnSignIn != null) {
            Timber.tag(TAG).d( "In SignInButton attached Listener");
            btnSignIn.setOnClickListener(this);
        }

        View demoRolesBtn = findViewById(R.id.demo_roles_button);
        if (demoRolesBtn != null) {
            if (BuildConfig.DEBUG) {
                demoRolesBtn.setVisibility(View.VISIBLE);
                demoRolesBtn.setOnClickListener(v -> DemoSessionBootstrap.showRolePickerDialog(this));
            } else {
                demoRolesBtn.setVisibility(View.GONE);
            }
        }

        /// Intialize Firebase
        FirebaseServiceAdapter.subscribeToTopic(this, "test");
        FirebaseServiceAdapter.getLegacyTokenOrNull(this);

        Timber.tag(TAG).d( "Pre performLogout is :%s", performLogout);
        Timber.tag(TAG).d( "Pre switchAccounts is :%s", switchAccounts);

        if (savedInstanceState == null) {
            Bundle b = new Bundle();
            b = getIntent().getExtras();
            if (b == null) {
                performLogout = false;
                switchAccounts = false;
            } else {
                performLogout = b.getBoolean("logout_is", false);
                switchAccounts = b.getBoolean("switch", false);
            }

            Timber.tag(TAG).d( "savedInstanceState is null");
        } else {
            performLogout = (Boolean) savedInstanceState.getSerializable("logout_is");
            switchAccounts = (Boolean) savedInstanceState.getSerializable("switch");

            Timber.tag(TAG).d( "savedInstanceState is not null");
        }

        if (performLogout == null) {
            performLogout = false;
        }

        if (switchAccounts == null) {
            switchAccounts = false;
        }

        if (performLogout) {
            if (btnSignIn.getVisibility() == View.GONE) {
                signOut();
                imageViewAppLogo.setVisibility(View.GONE);
            } else {
                imageViewAppLogo.setVisibility(View.VISIBLE);
            }
        }

        if (switchAccounts) {
            if (btnSignIn.getVisibility() == View.GONE) {
                Context context = this;
                register(context);
                imageViewAppLogo.setVisibility(View.GONE);
            } else {
                imageViewAppLogo.setVisibility(View.VISIBLE);
            }
        }

        if (General.isOnline()) {
            setSnackbar("Internet connection found ", "info");
        } else {
            setSnackbar("No internet connection found", "alert");
        }

        sharedPreferences = this.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        firstRun = sharedPreferences.getBoolean("first_run", true);
        LAST_USER_ACCOUNT_SUB_TYPE = sharedPreferences.getString("last_login_type", "Guest");

        Timber.tag(TAG).d( "firstRun in OnCreate %s", firstRun);

        if (firstRun) {
            showIntroduction(this);
            Timber.tag(TAG).d( "firstRun in showIntroduction %s", firstRun);
        } else {
            Timber.tag(TAG).d( "firstRun in else showIntroduction %s", firstRun);
        }

        Timber.tag(TAG).d( "firstRun in showIntroduction %s", firstRun);

        imageViewAppLogo.setImageResource(DrawableProvider.AppLogo(LAST_USER_ACCOUNT_SUB_TYPE));

        /*RelativeLayout relativeLayout = findViewById(R.id.layout);
        relativeLayout.setVisibility(View.GONE);
        AnimationDrawable animationDrawable = (AnimationDrawable) relativeLayout.getBackground();
        animationDrawable.setAlpha(200);
        animationDrawable.setEnterFadeDuration(1500);
        animationDrawable.setExitFadeDuration(3000);
        animationDrawable.start();*/
    }

    public void showIntroduction(Context context) {
        XintroActivityBuilder.with(context)
                .setPageTransformer(mPageTransformer)
                .withCustomImageLoader(mImageLoader)
                .addFragments(createFragments())
                .introduce();
    }

    private List<IntroFragmentModel> createFragments() {
        List<IntroFragmentModel> introFragmentModelList = new ArrayList<>();

        // first fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_welcome_title))
                .setSubTitle(getString(R.string.intro_welcome_sub_title))
                .setDescription(getString(R.string.intro_welcome_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("Main")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/welcome_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1JeEeaNR_eBZ0Rum_htzlj5EVtshoNNtC // 1J0n6t5l2nDRyvjbCmopzfMA-6dCQy42a
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // male student fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_student_title))
                .setSubTitle(getString(R.string.intro_student_sub_title))
                .setDescription(getString(R.string.intro_student_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("MaleStudent")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/male_student_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1zxPKUQVK4BdAu_eZMPi5N6kuQyfxE29-
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // teachers fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_teacher_title))
                .setSubTitle(getString(R.string.intro_teacher_sub_title))
                .setDescription(getString(R.string.intro_teacher_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("Teacher")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/teacher_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1OP7rsj40Xd88T2MzZELOVzDbCkl189wR
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // parents fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_guardian_title))
                .setSubTitle(getString(R.string.intro_guardian_sub_title))
                .setDescription(getString(R.string.intro_guardian_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("Guardian")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/guardian_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1zb9vZ1z7Y3piCTc50Jy0YYgcLUByhtd-
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // staff fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_staff_title))
                .setSubTitle(getString(R.string.intro_staff_sub_title))
                .setDescription(getString(R.string.intro_staff_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("Staff")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/staff_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1hlc-WwRmKyjXM2n04wUkjNuuRjmJcJ_E
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // Principals fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_principal_title))
                .setSubTitle(getString(R.string.intro_principal_sub_title))
                .setDescription(getString(R.string.intro_principal_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("Principal")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/principal_dark_540p.jpg") // 320p https://drive.google.com/uc?id=136GRdAaV3KWnN6U9Po9Yj_bMZ4s730gy
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // Alumni fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_ex_student_title))
                .setSubTitle(getString(R.string.intro_ex_student_sub_title))
                .setDescription(getString(R.string.intro_ex_student_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("ExStudent")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/ex_student_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1JfjQPrdYadOY-i74kkqNgRhurUSoKhAE
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // School Admins fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_school_admin_title))
                .setSubTitle(getString(R.string.intro_school_admin_sub_title))
                .setDescription(getString(R.string.intro_school_admin_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("SchoolAdmin")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/school_admin_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1wFpbQyspxLxfcLt4K6zw5Qb12QD-dYZe
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // Female student fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_female_student_title))
                .setSubTitle(getString(R.string.intro_female_student_sub_title))
                .setDescription(getString(R.string.intro_female_student_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("FemaleStudent")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/female_student_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1_EV-4CZ4lJzC3fOsplm4dL6HDh9fTAdv
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // Guests fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_guest_title))
                .setSubTitle(getString(R.string.intro_guest_sub_title))
                .setDescription(getString(R.string.intro_guest_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorDark("Guest")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/guest_dark_540p.jpg") // 320p https://drive.google.com/uc?id=1_W56wwNrnG-LrOtRU0tI7HK2y7STkn7E
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        // Price fragment
        introFragmentModelList.add(XintroFragmentBuilder.build()
                .setTitle(getString(R.string.intro_price_title))
                .setSubTitle(getString(R.string.intro_price_sub_title))
                .setDescription(getString(R.string.intro_price_description))
                .setTitleTextColor(ContextCompat.getColor(this, R.color.ColorWhite))
                .setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent("Guest")))
                .setGlideImage("https://thinktek.in/wp-content/uploads/2023/04/price_dark_320p.jpg") // 320p https://drive.google.com/uc?id=13RWu60csZf6J4nfP94c8XQtf8r-6S-Sr
                .setImage(R.drawable.aayaa_notification_logo_white)
                .compile());

        return introFragmentModelList;
    }

    @Override
    protected void onStart() {
        final Context context = this;
        super.onStart();
        OptionalPendingResult<GoogleSignInResult> opr = Auth.GoogleSignInApi.silentSignIn(googleApiClient);
        if (opr.isDone()) {
            // If the user's cached credentials are valid, the OptionalPendingResult will be "done"
            // and the GoogleSignInResult will be available instantly.
            Timber.tag(TAG).d( "Got cached sign-in");
            GoogleSignInResult result = opr.get();
            handleSignInResult(result, this);
        } else {
            // If the user has not previously signed in on this device or the sign-in has expired,
            // this asynchronous branch will attempt to sign in the user silently.  Cross-device
            // single sign-on will occur in this branch.
            showProgressDialog();
            Timber.tag(TAG).d( "Showing Progress Dialog");
            opr.setResultCallback(new ResultCallback<GoogleSignInResult>() {
                @Override
                public void onResult(GoogleSignInResult googleSignInResult) {
                    hideProgressDialog();
                    handleSignInResult(googleSignInResult, context);
                }
            });
        }
    }

    // [START onActivityResult]
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
        if (requestCode == RC_SIGN_IN) {
            GoogleSignInResult result = Auth.GoogleSignInApi.getSignInResultFromIntent(data);
            handleSignInResult(result, this);
        }
    }
    // [END onActivityResult]

    // [START handleSignInResult]
    private void handleSignInResult(GoogleSignInResult result, Context context) {
        Timber.tag(TAG).d( "handleSignInResult:%s", result.isSuccess());
        if (result.isSuccess()) {
            // Signed in successfully, show authenticated UI.
            GoogleSignInAccount acct = result.getSignInAccount();
            if (acct != null) {
                Timber.tag(TAG).d( "acct.getDisplayName() is :%s", acct.getDisplayName());
            } else {
                Timber.tag(TAG).d( "GoogleSignInAccount is NULL");
            }

            getProfileInformation(acct, context);

            if (!performLogout) {
                register(context);
            }

            Timber.tag(TAG).d( "handleSignInResult performLogout is :%s", performLogout);
            Timber.tag(TAG).d( "handleSignInResult switchAccounts is :%s", switchAccounts);


            if (USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("MaleStudentJr") ||
                    USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("FemaleStudentJr")) {
                if (switchAccounts) {
                    Timber.tag(TAG).d( "MaleStudentJr switching switchAccounts is :");
                    cleanPreviousLoginCache();
                }
                Timber.tag(TAG).d( "MaleStudentJr hhh:");
            }

            updateUI(true);
        } else {
            // Signed out, show unauthenticated UI.
            updateUI(false);
        }
    }
    // [END handleSignInResult]

    private void altSignOut() {
        googleApiClient.connect();
        googleApiClient.registerConnectionCallbacks(new GoogleApiClient.ConnectionCallbacks() {
            @Override
            public void onConnected(@Nullable Bundle bundle) {
                if (googleApiClient.isConnected()) {
                    Auth.GoogleSignInApi.signOut(googleApiClient).setResultCallback(new ResultCallback<Status>() {
                        @Override
                        public void onResult(@NonNull Status status) {
                            if (status.isSuccess()) {
                                Timber.tag(TAG).d( "User Logged out");
                                performLogout = false;
                                cleanPreviousLoginCache();
                                updateUI(false);
                            }
                        }
                    });
                }
            }

            @Override
            public void onConnectionSuspended(int i) {

            }
        });
    }

    @Override
    protected void onResume() {
        Timber.tag(TAG).d( "In onResume");
        super.onResume();
        if (!googleApiClient.isConnected()) {
            googleApiClient.connect();
        }
    }

    private void signIn() {
        Timber.tag(TAG).d( "Signing In");
        Intent signInIntent = Auth.GoogleSignInApi.getSignInIntent(googleApiClient);
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    public void signOut() {
        Timber.tag(TAG).d( "Signing Out");
        Auth.GoogleSignInApi.signOut(googleApiClient).setResultCallback(
                new ResultCallback<Status>() {
                    @Override
                    public void onResult(Status status) {
                        cleanPreviousLoginCache();
                        // [START_EXCLUDE]
                        updateUI(false);
                    }
                });
    }

    private void revokeAccess() {
        Timber.tag(TAG).d( "Access Revoked");
        Auth.GoogleSignInApi.revokeAccess(googleApiClient).setResultCallback(
                new ResultCallback<Status>() {
                    @Override
                    public void onResult(Status status) {
                        // [START_EXCLUDE]
                        updateUI(false);
                        // [END_EXCLUDE]
                    }
                });
    }

    @Override
    public void onConnectionFailed(ConnectionResult connectionResult) {
        // An unresolvable error has occurred and Google APIs (including Sign-In) will not
        // be available.
        Timber.tag(TAG).d( "onConnectionFailed:%s", connectionResult);
        setSnackbar("Could not connect to server", "warning");
    }

    private void showProgressDialog() {
        if (mProgressDialog == null) {
            mProgressDialog = new ProgressDialog(this);
            mProgressDialog.setMessage(getString(R.string.loading));
            mProgressDialog.setIndeterminate(true);
        }
    }

    private void hideProgressDialog() {
        if (mProgressDialog != null && mProgressDialog.isShowing()) {
            mProgressDialog.hide();
        }
    }

    private void updateUI(boolean isSignedIn) {
        Timber.tag(TAG).d( "UI updated");
        if (isSignedIn) {
            btnSignIn.setVisibility(View.GONE);
            imageViewAppLogo.setVisibility(View.GONE);
            ///  Set this to visible to debug

            hideProgressDialog();

            if (performLogout) {
                altSignOut();
            }
        } else {
            btnSignIn.setVisibility(View.VISIBLE);
            imageViewAppLogo.setVisibility(View.VISIBLE);
            hideProgressDialog();
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.sign_in_button) {// Signin button clicked
            Timber.tag(TAG).d("SignIn Clicked");
            signIn();
        }
    }

    public void cleanPreviousLoginCache() {
        String previousAccountKey = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;

        profileId = sharedPreferences.getString("google_profile_id", "00000000");
        if (!profileId.equalsIgnoreCase("00000000")) {
            String temptKey = key + profileId;
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putLong("api_call_time_" + temptKey, 0);
            editor.putLong(previousAccountKey, 0);
            editor.apply();
        }
    }

    private void getProfileInformation(GoogleSignInAccount acct, Context context) {
        Timber.tag(TAG).d( "Fetching Profile Reached here");
        String userSubAccountType = "Main";
        String personName = acct.getDisplayName();
        Uri personPhoto = acct.getPhotoUrl();
        String personPhotoUrl = null;
        if (personPhoto != null) {
            personPhotoUrl = personPhoto.toString();
        }
        String personGooglePlusProfile = acct.getId();
        String email = acct.getEmail();

        if (personPhotoUrl == null) {
            personPhotoUrl = "";
        }

        Timber.tag(TAG).d( "Fetching Profile personName - %s", personName);
        Timber.tag(TAG).d( "Fetching Profile email - %s", email);
        Timber.tag(TAG).d( "Fetching Profile personPhotoUrl - %s", personPhotoUrl);

        // by default the profile url gives 50x50 px image only
        // we can replace the value with whatever dimension we want by
        // replacing sz=X
        if (!personPhotoUrl.isEmpty()) {
            personPhotoUrl = personPhotoUrl.substring(0,
                    personPhotoUrl.length() - 2)
                    + 400;
        }

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("google_profile_image", personPhotoUrl);
        editor.putString("google_profile_name", personName);
        editor.putString("google_profile_email", email);
        editor.putString("google_profile_id", personGooglePlusProfile);
        editor.putString("user_sub_account_type", userSubAccountType);
        editor.putBoolean("first_run", false);
        editor.apply();

        Timber.tag(TAG).d( "getProfileInformation first_run set as false");

        USER_NAME = personName;
        USER_PROFILE_IMAGE = personPhotoUrl;
    }

    public void setSnackbar(String message, String type) {
        snackbar = Snackbar.make(rootLayout, message, Snackbar.LENGTH_LONG)
                .setAction("Action", null);
        switch (type) {
            case "alert":
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "connecting":
                General.ColoredSnackbar.connecting(snackbar).show();
                break;
            case "info":
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            default:
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    public void register(Context context) {
        boolean isOnline;
        avLoadingIndicatorView.setVisibility(View.VISIBLE);
        avLoadingIndicatorView.show();
        imageViewBackgroundImage.setVisibility(View.GONE);
        rootLayout.setBackground(ContextCompat.getDrawable(rootLayout.getContext(),
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));
        avLoadingIndicatorView.setIndicatorColor(ContextCompat.getColor(avLoadingIndicatorView.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        setSnackbar("Trying to connect to " + APP_NAME + "'s servers ..", "connecting");
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;

        isOnline = General.isOnline();

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Timber.tag(TAG).d( "cache timeRightNow %s", String.valueOf(timeRightNow));
        long lastApiCallTime;
        profileId = sharedPreferences.getString("google_profile_id", "00000000");
        if (!profileId.equalsIgnoreCase("00000000")) {
            String temptKey = key + profileId;
            lastApiCallTime = sharedPreferences.getLong("api_call_time_" + temptKey, 0);
        } else {
            lastApiCallTime = 0;
        }

        Timber.tag(TAG).d( "cache lastApiCallTime %s", String.valueOf(lastApiCallTime));

        long tempLastApiCallTime;
        if (timeRightNow != lastApiCallTime) {
            tempLastApiCallTime = lastApiCallTime + updateFrequency;
        } else {
            tempLastApiCallTime = timeRightNow - 1;
        }

        if (lastApiCallTime == 0) {
            Timber.tag(TAG).d( "lastApiCallTime == 0");
            performTheCall(context, isOnline, firstRun);
        } else {
            Timber.tag(TAG).d( "cache tempLastApiCallTime %s", String.valueOf(tempLastApiCallTime));
            if (timeRightNow != lastApiCallTime) {
                Timber.tag(TAG).d( "New response called");
                if (timeRightNow > tempLastApiCallTime) {
                    Timber.tag(TAG).d( "timeRightNow > tempLastApiCallTime");
                    performTheCall(context, isOnline, firstRun);
                } else {
                    /*Cache*/
                    Timber.tag(TAG).d( "Using cache 1");
                    usingSavedResponse(context);
                }
            } else {
                /*Cache*/
                Timber.tag(TAG).d( "Using cache 2");
                usingSavedResponse(context);
            }
        }
    }

    private void usingSavedResponse(Context context) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String temptKey = key + profileId;
        String response = sharedPreferences.getString(temptKey, defaultValue);
        Timber.tag(TAG).d( "JSON Saved Response %s", response);
        if (!response.equals(defaultValue)) {
            if (response != null && !response.isEmpty()) {
                onResponseBody(response, context, true);
            } else {
                setSnackbar("There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
            }
        }
    }

    private void performTheCall(final Context context, boolean isOnline, final Boolean firstRun) {
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Timber.tag(TAG).d( "Response register %s", response);
                        snackbar.dismiss();
                        avLoadingIndicatorView.hide();
                        onResponseBody(response, context, false);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Timber.tag(TAG).d( "Error on volley onErrorResponse %s", volleyError.getMessage());
                        snackbar.dismiss();
                        avLoadingIndicatorView.hide();
                        volleyError.printStackTrace();

                        Timber.tag(TAG).d("VolleyError %s Retry attempt %s", String.valueOf(volleyError), String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));


                        setSnackbar("Could not reach server trying again (" + VOLLEY_CONNECTION_ATTEMPT_NUMBER + ")",
                                "info");
                        if (volleyError instanceof NetworkError) {
                            Timber.tag(TAG).d( "Oops. NetworkError error!");
                            setSnackbar("No internet connection found", "alert");
                        } else if (volleyError instanceof ServerError) {
                            Timber.tag(TAG).d( "Oops. ServerError error!");
                            Intent intent = new Intent(context, CouldNotReachServerErrorActivity.class);
                            overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            startActivity(intent);
                            finish();
                        } else if (volleyError instanceof AuthFailureError) {
                            Timber.tag(TAG).d( "Oops. AuthFailureError error!");
                        } else if (volleyError instanceof ParseError) {
                            Timber.tag(TAG).d( "Oops. ParseError error!");
                        } else if (volleyError instanceof TimeoutError) {
                            Timber.tag(TAG).d( "Oops. Timeout error!");
                            Intent intent = new Intent(context, CouldNotReachServerErrorActivity.class);
                            overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            startActivity(intent);
                            finish();
                        } else {
                            Timber.tag(TAG).d( "Oops. Unexpected error!");
                            finish();
                        }
                    }
                }) {

                    @Override
                    public String getBodyContentType() {
                        return "application/x-www-form-urlencoded; charset=UTF-8";
                    }

                    @Override
                    protected Map<String, String> getParams() throws AuthFailureError {
                        Map<String, String> params = new HashMap<String, String>();
                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                        String userName = sharedPreferences.getString("google_profile_name", "Default Username");
                        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
                        String userPicUrl = sharedPreferences.getString("google_profile_image", "");
                        profileId = sharedPreferences.getString("google_profile_id", "00000000");
                        String deviceType = Build.MANUFACTURER + " " + Build.MODEL + " " + Build.VERSION.RELEASE
                                + " API-" + Build.VERSION.SDK_INT;
                        String countryCode = null;
                        TelephonyManager telephonyManager = (TelephonyManager) MyApplication.getAppContext().getSystemService(Context.TELEPHONY_SERVICE);
                        // Get network country iso
                        if (telephonyManager.getNetworkCountryIso() != null
                                && !telephonyManager.getNetworkCountryIso().equals("")) {
                            countryCode = telephonyManager.getNetworkCountryIso();
                        }

                        if (countryCode == null) {
                            countryCode = "";
                        }

                        if (userName == null) {
                            userName = "";
                        }

                        if (email == null) {
                            email = "";
                        }

                        if (userPicUrl == null) {
                            userPicUrl = "";
                        }

                        if (profileId == null) {
                            profileId = "";
                        }
                        String phoneNumber = "0000000000";

                        params.put("profile_id", profileId);
                        params.put("email", email);
                        params.put("name", userName);
                        params.put("phone", phoneNumber);
                        params.put("app_user_version", String.valueOf(APP_VERSION));
                        params.put("country_code", countryCode);
                        params.put("device_type", deviceType);
                        params.put("user_google_profile_pic", userPicUrl);
                        params.put("is_compressed", String.valueOf(IS_COMPRESSED));

                        Timber.tag(TAG).d( "profile_id is :%s", profileId);
                        Timber.tag(TAG).d( "email is :%s", email);
                        Timber.tag(TAG).d( "name is :%s", userName);
                        Timber.tag(TAG).d( "phone is :%s", phoneNumber);
                        Timber.tag(TAG).d( "app_user_version is :%s", String.valueOf(APP_VERSION));
                        Timber.tag(TAG).d( "country_code is :%s", countryCode);
                        Timber.tag(TAG).d( "device_type is :%s", deviceType);
                        Timber.tag(TAG).d( "user_google_profile_pic is :%s", userPicUrl);
                        Timber.tag(TAG).d( "is_compressed %s", String.valueOf(IS_COMPRESSED));
                        return params;
                    }
                };

                gZipRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        // Here goes the new timeout
                        Timber.tag(TAG).d( "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_20_SECONDS;
                    }

                    @Override
                    public int getCurrentRetryCount() {
                        // The max number of attempts
                        Timber.tag(TAG).d( "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }

                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        // Here you could check if the retry count has gotten
                        // To the max number, and if so, send a VolleyError msg
                        // or something
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Timber.tag(TAG).d( "retry called");
                        Timber.tag(TAG).d( "VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        } else {
                            setSnackbar("Retying.. Attempt number " + VOLLEY_CONNECTION_ATTEMPT_NUMBER, "info");
                        }
                    }
                });

                // Add a request (in this example, called gZipRequest) to your RequestQueue.
                MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Timber.tag(TAG).d( "Response register %s", response);
                        snackbar.dismiss();
                        avLoadingIndicatorView.hide();
                        onResponseBody(response, context, false);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Timber.tag(TAG).d( "Error on volley onErrorResponse %s", volleyError.getMessage());
                        snackbar.dismiss();
                        avLoadingIndicatorView.hide();
                        volleyError.printStackTrace();

                        Timber.tag(TAG).d("VolleyError %s Retry attempt %s", String.valueOf(volleyError), String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));


                        setSnackbar("Could not reach server trying again (" + VOLLEY_CONNECTION_ATTEMPT_NUMBER + ")",
                                "info");
                        if (volleyError instanceof NetworkError) {
                            Timber.tag(TAG).d( "Oops. NetworkError error!");
                            setSnackbar("No internet connection found", "alert");
                        } else if (volleyError instanceof ServerError) {
                            Timber.tag(TAG).d( "Oops. ServerError error!");
                            Intent intent = new Intent(context, CouldNotReachServerErrorActivity.class);
                            overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            startActivity(intent);
                            finish();
                        } else if (volleyError instanceof AuthFailureError) {
                            Timber.tag(TAG).d( "Oops. AuthFailureError error!");
                        } else if (volleyError instanceof ParseError) {
                            Timber.tag(TAG).d( "Oops. ParseError error!");
                        } else if (volleyError instanceof TimeoutError) {
                            Timber.tag(TAG).d( "Oops. Timeout error!");
                            Intent intent = new Intent(context, CouldNotReachServerErrorActivity.class);
                            overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            startActivity(intent);
                            finish();
                        } else {
                            Timber.tag(TAG).d( "Oops. Unexpected error!");
                            finish();
                        }
                    }
                }) {

                    @Override
                    public String getBodyContentType() {
                        return "application/x-www-form-urlencoded; charset=UTF-8";
                    }

                    @Override
                    protected Map<String, String> getParams() throws AuthFailureError {
                        Map<String, String> params = new HashMap<String, String>();
                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                        String userName = sharedPreferences.getString("google_profile_name", "Default Username");
                        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
                        String userPicUrl = sharedPreferences.getString("google_profile_image", "default@gmail.com");
                        profileId = sharedPreferences.getString("google_profile_id", "00000000");
                        String deviceType = Build.MANUFACTURER + " " + Build.MODEL + " " + Build.VERSION.RELEASE
                                + " API-" + Build.VERSION.SDK_INT;
                        String countryCode = null;
                        TelephonyManager telephonyManager = (TelephonyManager) MyApplication.getAppContext().getSystemService(Context.TELEPHONY_SERVICE);
                        // Get network country iso
                        if (telephonyManager.getNetworkCountryIso() != null
                                && !telephonyManager.getNetworkCountryIso().equals("")) {
                            countryCode = telephonyManager.getNetworkCountryIso();
                        }

                        if (countryCode == null) {
                            countryCode = "";
                        }

                        if (userName == null) {
                            userName = "";
                        }

                        if (email == null) {
                            email = "";
                        }

                        if (userPicUrl == null) {
                            userPicUrl = "";
                        }

                        if (profileId == null) {
                            profileId = "";
                        }
                        String phoneNumber = "0000000000";

                        params.put("profile_id", profileId);
                        params.put("email", email);
                        params.put("name", userName);
                        params.put("phone", phoneNumber);
                        params.put("app_user_version", String.valueOf(APP_VERSION));
                        params.put("country_code", countryCode);
                        params.put("device_type", deviceType);
                        params.put("user_google_profile_pic", userPicUrl);
                        params.put("is_compressed", String.valueOf(IS_COMPRESSED));

                        Timber.tag(TAG).d( "profile_id is :%s", profileId);
                        Timber.tag(TAG).d( "email is :%s", email);
                        Timber.tag(TAG).d( "name is :%s", userName);
                        Timber.tag(TAG).d( "phone is :%s", phoneNumber);
                        Timber.tag(TAG).d( "app_user_version is :%s", String.valueOf(APP_VERSION));
                        Timber.tag(TAG).d( "country_code is :%s", countryCode);
                        Timber.tag(TAG).d( "device_type is :%s", deviceType);
                        Timber.tag(TAG).d( "user_google_profile_pic is :%s", userPicUrl);
                        Timber.tag(TAG).d( "is_compressed %s", String.valueOf(IS_COMPRESSED));
                        return params;
                    }
                };

                stringRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        // Here goes the new timeout
                        Timber.tag(TAG).d( "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_20_SECONDS;
                    }

                    @Override
                    public int getCurrentRetryCount() {
                        // The max number of attempts
                        Timber.tag(TAG).d( "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }

                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        // Here you could check if the retry count has gotten
                        // To the max number, and if so, send a VolleyError msg
                        // or something
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Timber.tag(TAG).d( "retry called");
                        Timber.tag(TAG).d( "VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        } else {
                            setSnackbar("Retying.. Attempt number " + VOLLEY_CONNECTION_ATTEMPT_NUMBER, "info");
                        }
                    }
                });
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        }
    }

    private void onResponseBody(String response,
                                Context context,
                                boolean usingSavedResponse) {
        if (response != null && !response.isEmpty()) {
            GsonBuilder builder = new GsonBuilder();
            Gson mGson = builder.create();

            Boolean error;
            String errorMessage;

            RegistrationBasicModel mRegistrationBasicModel = mGson.fromJson(response, RegistrationBasicModel.class);
            error = mRegistrationBasicModel.getError();
            errorMessage = mRegistrationBasicModel.getErrorMessage();

            sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

            if (!error) {
                if (!usingSavedResponse) {
                    String tempKey = key + profileId;
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            boolean isPrime;
            Boolean userBlocked;
            Boolean otpPassed;
            String userBlockedMessage;
            String moveTo;
            String userId;
            String publicApiToken;
            String appUpdate;
            String appUpdateImageLink;
            int hasResume, hasJobProfile, jobProfileId;
            String resumeLink = "";


            if (error) {
                setSnackbar("Error : " + errorMessage, "alert");
            } else {
                isPrime = mRegistrationBasicModel.getIsPrime();
                userBlocked = mRegistrationBasicModel.getUserBlocked();
                userBlockedMessage = mRegistrationBasicModel.getUserBlockedMessage();
                moveTo = mRegistrationBasicModel.getMoveTo();
                userId = mRegistrationBasicModel.getUserId();
                hasResume = mRegistrationBasicModel.getHasResume();
                hasJobProfile = mRegistrationBasicModel.getHasJobProfile();
                jobProfileId = mRegistrationBasicModel.getJobProfileId();
                resumeLink = mRegistrationBasicModel.getResumeLink();

                appUpdate = mRegistrationBasicModel.getAppUpdate();
                appUpdateImageLink = mRegistrationBasicModel.getAppUpdateImageLink();
                otpPassed = mRegistrationBasicModel.getOtpPassed();

                HAS_RESUME = hasResume;
                HAS_JOB_PROFILE = hasJobProfile;
                JOB_PROFILE_ID = jobProfileId;
                RESUME_LINK = resumeLink;

                OTP_VERIFIED = otpPassed;
                Timber.tag(TAG).d( "otpPassed %s", otpPassed);
                publicApiToken = mRegistrationBasicModel.getPublicApiToken();
                PUBLIC_API_TOKEN = publicApiToken;
                USER_ID = userId;
                IS_PRIME = isPrime;
                if (IS_PRIME) {
                    IS_PRIME_STRING = "true";
                } else {
                    IS_PRIME_STRING = "false";
                }

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("user_id", userId);
                editor.putString(userId + "_" + "public_api_token", publicApiToken);
                editor.putBoolean(userId + "_" + "otp", otpPassed); // gps_record /* otpPassed */
                editor.apply();

                if (userBlocked) {
                    Timber.tag(TAG).d( "User is blocked");
                    Intent intent = new Intent(getApplicationContext(), UserBlockedActivity.class);
                    intent.putExtra("user_blocked_message", userBlockedMessage);
                    startActivity(intent);
                    overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    finish();
                } else {
                    Timber.tag(TAG).d( "User is prime");
                    if (moveTo.equals("stage5")) {
                        Timber.tag(TAG).d( "User is prime stage5");

                        USER_PRIME_ID = mRegistrationBasicModel.getPrimeId();
                        SCHOOL_ID = mRegistrationBasicModel.getSchoolId();
                        GUEST_SCHOOL_ID = mRegistrationBasicModel.getGuestSchoolId();
                        RegistrationPrimeAccountsModel registrationPrimeAccountsModel = mRegistrationBasicModel.getRegistrationPrimeAccountsModel();
                        int isStudent = 0, isTeacher = 0, isGuardian = 0, isExStudent = 0,
                                isStaff = 0, isPrincipal = 0, isMain = 0, isTrustee = 0,
                                isSchoolAdmin = 0, hasSchoolBusService = 0, hasChat = 0,
                        hasContact = 0, hasNews = 0;
                        int userProfilePicSet, userHomeRectanglePicSet;
                        String userHomeSquareImageLink, userRectangleImageLink;
                        RegistrationAccountsModel registrationAccountsModel;

                        if (isPrime) {
                            registrationAccountsModel = registrationPrimeAccountsModel.getRegistrationAccountsModel();

                            try {
                                hasChat = registrationPrimeAccountsModel.getHasChat();
                                hasContact = registrationPrimeAccountsModel.getHasContacts();
                                hasNews = registrationPrimeAccountsModel.getHasNews();
                                hasSchoolBusService = registrationPrimeAccountsModel.getHasSchoolBusService();
                                SharedPreferences.Editor editorTemp = sharedPreferences.edit();
                                editorTemp.putInt("user_school_id", SCHOOL_ID);
                                editorTemp.putInt("user_guest_school_id", GUEST_SCHOOL_ID);
                                editorTemp.putInt("user_has_school_bus_service", hasSchoolBusService);
                                editorTemp.putInt("user_has_chat", hasChat);
                                editorTemp.putInt("user_has_contact", hasContact);
                                editorTemp.putInt("user_has_news", hasNews);
                                editorTemp.putString("user_school_name", SCHOOL_NAME);

                                isStudent = registrationPrimeAccountsModel.getIsStudent();
                                isTeacher = registrationPrimeAccountsModel.getIsTeacher();
                                isGuardian = registrationPrimeAccountsModel.getIsGuardian();
                                isExStudent = registrationPrimeAccountsModel.getIsExStudent();
                                isStaff = registrationPrimeAccountsModel.getIsStaff();
                                isPrincipal = registrationPrimeAccountsModel.getIsPrincipal();
                                isMain = registrationPrimeAccountsModel.getIsMain();
                                isTrustee = registrationPrimeAccountsModel.getIsTrustee();
                                isSchoolAdmin = registrationPrimeAccountsModel.getIsSchoolAdmin();
                                SCHOOL_NAME = registrationPrimeAccountsModel.getSchoolTitle();

                                userProfilePicSet = registrationPrimeAccountsModel.getUserProfilePicSet();
                                userHomeSquareImageLink = registrationPrimeAccountsModel.getUserHomeSquareImage();
                                userHomeRectanglePicSet = registrationPrimeAccountsModel.getUserHomeRectangleImageSet();
                                userRectangleImageLink = registrationPrimeAccountsModel.getUserHomeRectangleImage();


                                USER_NAME = registrationPrimeAccountsModel.getFirstName() + " " + registrationPrimeAccountsModel.getLastName();

                                Timber.tag(TAG).d( "Sex%s", registrationPrimeAccountsModel.getSex());

                                editorTemp.putString("google_profile_name", USER_NAME);
                                editorTemp.putString("user_first_name", registrationPrimeAccountsModel.getFirstName());
                                editorTemp.putString("user_middle_name", registrationPrimeAccountsModel.getMiddleName());
                                editorTemp.putString("user_last_name", registrationPrimeAccountsModel.getLastName());
                                editorTemp.putInt("user_profile_pic_set", userProfilePicSet);
                                editorTemp.putString("user_home_square_image", userHomeSquareImageLink);
                                editorTemp.putInt("user_home_rectangle_image_set", userHomeRectanglePicSet);
                                editorTemp.putString("user_home_rectangle_image", userRectangleImageLink);
                                editorTemp.putString("user_status", registrationPrimeAccountsModel.getUserStatus());
                                editorTemp.apply();

                            } catch (Exception e) {
                                //  Block of code to handle errors
                            }

                        } else {
                            isStudent = 0;
                            isTeacher = 0;
                            isGuardian = 0;
                            isExStudent = 0;
                            isStaff = 0;
                            isPrincipal = 0;
                            isMain = 0;
                            isTrustee = 0;
                            isSchoolAdmin = 0;
                            registrationAccountsModel = mRegistrationBasicModel.getRegistrationAccountsModel();
                        }


                        RegistrationAccountStudent registrationAccountStudent = registrationAccountsModel.getRegistrationAccountStudent();
                        RegistrationAccountTeacher registrationAccountTeacher = registrationAccountsModel.getRegistrationAccountTeacher();
                        RegistrationAccountGuardian registrationAccountGuardian = registrationAccountsModel.getRegistrationAccountGuardian();
                        RegistrationAccountExStudent registrationAccountExStudent = registrationAccountsModel.getRegistrationAccountExStudent();
                        RegistrationAccountStaff registrationAccountStaff = registrationAccountsModel.getRegistrationAccountStaff();
                        RegistrationAccountPrincipal registrationAccountPrincipal = registrationAccountsModel.getRegistrationAccountPrincipal();
                        RegistrationAccountMain registrationAccountMain = registrationAccountsModel.getRegistrationAccountMain();
                        RegistrationAccountTrustee registrationAccountTrustee = registrationAccountsModel.getRegistrationAccountTrustee();
                        RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin = registrationAccountsModel.getRegistrationAccountSchoolAdmin();
                        RegistrationAccountGuest registrationAccountGuest = registrationAccountsModel.getRegistrationAccountGuest();

                        Intent intent;
                        switch (appUpdate) {
                            case "compulsory":
                            case "Compulsory": {
                                intent = new Intent(getApplicationContext(), UpdateCheckActivity.class);
                                intent.putExtra("app_update", appUpdate);
                                intent.putExtra("app_update_image_link", appUpdateImageLink);
                                intent.putExtra("otp_verified", otpPassed);
                                intent.putExtra("switch_accounts", switchAccounts);
                            }
                            break;

                            case "optional":
                            case "Optional": {
                                intent = new Intent(getApplicationContext(), UpdateCheckActivity.class);
                                intent.putExtra("app_update", appUpdate);
                                intent.putExtra("app_update_image_link", appUpdateImageLink);
                                intent.putExtra("otp_verified", otpPassed);
                                intent.putExtra("switch_accounts", switchAccounts);
                            }
                            break;

                            case "unavailable":
                            case "Unavailable": {
                                intent = new Intent(getApplicationContext(), AccountSelectionActivity.class);
                                intent.putExtra("app_update", appUpdate);
                                intent.putExtra("app_update_image_link", appUpdateImageLink);
                                intent.putExtra("otp_verified", otpPassed);
                                intent.putExtra("switch_accounts", switchAccounts);
                            }
                            break;

                            default: {
                                intent = new Intent(getApplicationContext(), AccountSelectionActivity.class);
                                intent.putExtra("app_update", appUpdate);
                                intent.putExtra("app_update_image_link", appUpdateImageLink);
                                intent.putExtra("otp_verified", otpPassed);
                                intent.putExtra("switch_accounts", switchAccounts);
                            }
                            break;
                        }

                        Gson gson = new Gson();

                        if (isStudent > 0) {
                            String registrationAccountStudentString = gson.toJson(registrationAccountStudent);
                            intent.putExtra("registration_account_student", registrationAccountStudentString);
                        }
                        intent.putExtra("student_account_valid", registrationAccountStudent.getAccountValid());
                        intent.putExtra("student_account_pic", registrationAccountStudent.getAccountPic());
                        intent.putExtra("student_move_to", registrationAccountStudent.getMoveTo());
                        Timber.tag(TAG).d( "Student account pic%s", registrationAccountStudent.getAccountPic());

                        if (isTeacher > 0) {
                            String registrationAccountTeacherString = gson.toJson(registrationAccountTeacher);
                            intent.putExtra("registration_account_teacher", registrationAccountTeacherString);
                        }
                        intent.putExtra("teacher_account_valid", registrationAccountTeacher.getAccountValid());
                        intent.putExtra("teacher_account_pic", registrationAccountTeacher.getAccountPic());
                        intent.putExtra("teacher_move_to", registrationAccountTeacher.getMoveTo());

                        if (isGuardian > 0) {
                            String registrationAccountGuardianString = gson.toJson(registrationAccountGuardian);
                            intent.putExtra("registration_account_guardian", registrationAccountGuardianString);
                        }
                        intent.putExtra("guardian_account_valid", registrationAccountGuardian.getAccountValid());
                        intent.putExtra("guardian_account_pic", registrationAccountGuardian.getAccountPic());
                        intent.putExtra("guardian_move_to", registrationAccountGuardian.getMoveTo());

                        if (isStaff > 0) {
                            String registrationAccountStaffString = gson.toJson(registrationAccountStaff);
                            intent.putExtra("registration_account_staff", registrationAccountStaffString);
                        }
                        intent.putExtra("staff_account_valid", registrationAccountStaff.getAccountValid());
                        intent.putExtra("staff_account_pic", registrationAccountStaff.getAccountPic());
                        intent.putExtra("staff_move_to", registrationAccountStaff.getMoveTo());

                        if (isPrincipal > 0) {
                            String registrationAccountPrincipalString = gson.toJson(registrationAccountPrincipal);
                            intent.putExtra("registration_account_principal", registrationAccountPrincipalString);
                        }
                        intent.putExtra("principal_account_valid", registrationAccountPrincipal.getAccountValid());
                        intent.putExtra("principal_account_pic", registrationAccountPrincipal.getAccountPic());
                        intent.putExtra("principal_move_to", registrationAccountPrincipal.getMoveTo());

                        if (isExStudent > 0) {
                            String registrationAccountExStudentString = gson.toJson(registrationAccountExStudent);
                            intent.putExtra("registration_account_ex_student", registrationAccountExStudentString);
                        }
                        intent.putExtra("ex_student_account_valid", registrationAccountExStudent.getAccountValid());
                        intent.putExtra("ex_student_account_pic", registrationAccountExStudent.getAccountPic());
                        intent.putExtra("ex_student_move_to", registrationAccountExStudent.getMoveTo());

                        if (isSchoolAdmin > 0) {
                            String registrationAccountSchoolAdminString = gson.toJson(registrationAccountSchoolAdmin);
                            intent.putExtra("registration_account_school_admin", registrationAccountSchoolAdminString);
                        }
                        intent.putExtra("school_admin_account_valid", registrationAccountSchoolAdmin.getAccountValid());
                        intent.putExtra("school_admin_account_pic", registrationAccountSchoolAdmin.getAccountPic());
                        intent.putExtra("school_admin_move_to", registrationAccountSchoolAdmin.getMoveTo());

                        if (isMain > 0) {
                            String registrationAccountMainString = gson.toJson(registrationAccountMain);
                            intent.putExtra("registration_account_main", registrationAccountMainString);
                        }
                        intent.putExtra("main_account_valid", registrationAccountMain.getAccountValid());
                        intent.putExtra("main_account_pic", registrationAccountMain.getAccountPic());
                        intent.putExtra("main_move_to", registrationAccountMain.getMoveTo());

                        if (isTrustee > 0) {
                            String registrationAccountTrusteeString = gson.toJson(registrationAccountTrustee);
                            intent.putExtra("registration_account_trustee", registrationAccountTrusteeString);
                        }
                        intent.putExtra("trustee_account_valid", registrationAccountTrustee.getAccountValid());
                        intent.putExtra("trustee_account_pic", registrationAccountTrustee.getAccountPic());
                        intent.putExtra("trustee_move_to", registrationAccountTrustee.getMoveTo());

                        intent.putExtra("guest_account_valid", registrationAccountGuest.getAccountValid());
                        intent.putExtra("guest_account_pic", registrationAccountGuest.getAccountPic());
                        intent.putExtra("guest_user_sub_account_type", registrationAccountGuest.getUserAccountSubType());
                        intent.putExtra("guest_move_to", registrationAccountGuest.getMoveTo());

                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        startActivity(intent);
                        finish();
                    } else if (moveTo.equals("stage2")) {
                        Timber.tag(TAG).d( "stage2 : %s", moveTo);
                        Intent intent = new Intent(getApplicationContext(), AccountSchoolSelectionActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        } else {
            setSnackbar("There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
        }
    }

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView()
                    .setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}
