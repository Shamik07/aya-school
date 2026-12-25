package in.thinktek.aayaa.ui.activity.viewpager;

import static in.thinktek.aayaa.tools.AppConstants.CONVERSATIONS_LIST_OF_OTHER_PLAYERS;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_IS_ONLINE;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.viewPagerAdapter.ViewPagerConversationGameAdapter;
import in.thinktek.aayaa.model.lists.conversations.ConversationsOtherPlayersModel;
import in.thinktek.aayaa.model.lists.conversations.ConversationsOtherPlayersObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.GpsService;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class ConversationGameActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private BroadcastReceiver broadcastReceiver;

    public static final String TAG = ConversationGameActivity.class.getSimpleName();
    private static final int FIVE_MINUTES = 1000 * 60 * 5; // 1000 * 60 * 5 = 5 mins;

    //This is our tablayout
    private TabLayout tabLayout;
    public ViewPager viewPager;
    ViewPagerConversationGameAdapter adapter;
    private CoordinatorLayout coordinatorLayout;
    private TextView textViewAppTitle,textViewAppSubTitle;
    AppBarLayout appBarLayout;
    Snackbar snackbar;
    SharedPreferences sharedPreferences;
    String activityTitle = "";

    private boolean pendingIntroAnimation;

    int pagerPosition = 0;
    int currentTheme = 1;
    int conversationGameId = 0,isCreator = 0,isClosed = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        /* Set theme*/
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

        /* FOR FULL IMMERSION ACTIVATE THIS
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    */

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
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

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        setContentView(R.layout.activity_base_3);

        conversationGameId = getIntent().getIntExtra("conversation_game_id",0);
        isCreator = getIntent().getIntExtra("is_creator",0);
        isClosed = getIntent().getIntExtra("is_closed",0);

        activityTitle = getIntent().getStringExtra("activity_title");
        pagerPosition = getIntent().getIntExtra("pager_position", 0);

        coordinatorLayout = findViewById(R.id.root_layout);
        appBarLayout = findViewById(R.id.app_bar_layout);

        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);

        initialSetup(this);

        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        tabLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        tabLayout.setupWithViewPager(viewPager);
        tabLayout.setSelectedTabIndicatorColor(ContextCompat.getColor(this,
                ColorProvider.ColorTabScroller(USER_SUB_ACCOUNT_TYPE)));
        tabLayout.setTabTextColors(ContextCompat.getColor(this,
                ColorProvider.ColorTabScrollerTextUnSelected(USER_SUB_ACCOUNT_TYPE)),
                ContextCompat.getColor(this, ColorProvider.ColorTabScroller(USER_SUB_ACCOUNT_TYPE)));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }

        ViewGroup vg = (ViewGroup) tabLayout.getChildAt(0);
        int tabsCount = vg.getChildCount();
        for (int j = 0; j < tabsCount; j++) {
            ViewGroup vgTab = (ViewGroup) vg.getChildAt(j);
            int tabChildsCount = vgTab.getChildCount();
            for (int i = 0; i < tabChildsCount; i++) {
                View tabViewChild = vgTab.getChildAt(i);
                if (tabViewChild instanceof TextView) {
                    ((TextView) tabViewChild).setTypeface(mTypefaceHeading);
                }
            }
        }

        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
        tabLayout.setTabMode(TabLayout.MODE_SCROLLABLE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false);
        if (gpsRecord) {
            if (!runtime_permissions()) {
                Intent i = new Intent(getApplicationContext(), GpsService.class);
                startService(i);
                Log.d(TAG, "!runtime_permissions ApplicationsActivity");

                scheduleNotify();
            }
        } else {
            Intent i = new Intent(getApplicationContext(), GpsService.class);
            stopService(i);
        }
        USER_IS_ONLINE = 1;
        General.setResetUserOnline(this, "applications_activity");

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
        }
    }

    private boolean runtime_permissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            Log.d(TAG, "runtime_permissions TRUE " + TAG);
            return true;
        }
        Log.d(TAG, "runtime_permissions FALSE " + TAG);
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            Log.d(TAG, "onRequestPermissionsResult 100 " + TAG);
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false);
                if (gpsRecord) {
                    if (!runtime_permissions()) {
                        Intent i = new Intent(getApplicationContext(), GpsService.class);
                        startService(i);
                        Log.d(TAG, "!runtime_permissions " + TAG);
                    }
                } else {
                    Intent i = new Intent(getApplicationContext(), GpsService.class);
                    stopService(i);
                }
            } else {
                runtime_permissions();
                Log.d(TAG, "onRequestPermissionsResult else " + TAG);
            }
        }
    }

    public void initialSetup(final Context context){
            if(General.isOnline()){
                String url = URL_API + CONVERSATIONS_LIST_OF_OTHER_PLAYERS;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response CONVERSATIONS_LIST_OF_OTHER_PLAYERS " + response);
                            if (!response.isEmpty()) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;

                                ConversationsOtherPlayersObjectModel conversationsOtherPlayersObjectModel =
                                        mGson.fromJson(response, ConversationsOtherPlayersObjectModel.class);
                                error = conversationsOtherPlayersObjectModel.isError();

                                if (error) {
                                    setSnackbar("Error when trying to set up game. Exit and try again !", "alert");
                                } else {
                                    List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel =
                                            conversationsOtherPlayersObjectModel.getListOfConversationsOtherPlayersModel();
                                    setViews(listOfConversationsOtherPlayersModel);
                                }
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse CONVERSATIONS_LIST_OF_OTHER_PLAYERS " + error.toString());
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

                            params.put("conversation_game_id", String.valueOf(conversationGameId));
                            Log.d(TAG, "conversation_game_id " + String.valueOf(conversationGameId));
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
                            Log.d(TAG, "Response CONVERSATIONS_LIST_OF_OTHER_PLAYERS " + response);
                            if (!response.isEmpty()) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;

                                ConversationsOtherPlayersObjectModel conversationsOtherPlayersObjectModel =
                                        mGson.fromJson(response, ConversationsOtherPlayersObjectModel.class);
                                error = conversationsOtherPlayersObjectModel.isError();

                                if (error) {
                                    setSnackbar("Error when trying to set up game. Exit and try again !", "alert");
                                } else {
                                    List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel =
                                            conversationsOtherPlayersObjectModel.getListOfConversationsOtherPlayersModel();
                                    setViews(listOfConversationsOtherPlayersModel);
                                }
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse CONVERSATIONS_LIST_OF_OTHER_PLAYERS " + error.toString());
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

                            params.put("conversation_game_id", String.valueOf(conversationGameId));
                            Log.d(TAG, "conversation_game_id " + String.valueOf(conversationGameId));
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
    }

    private void setViews(List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel) {
        if (viewPager != null && listOfConversationsOtherPlayersModel != null) {
            initializeTabs(listOfConversationsOtherPlayersModel);
            viewPager.setCurrentItem(pagerPosition, true);
        }
    }

    @Override
    public void supportInvalidateOptionsMenu() {
        super.supportInvalidateOptionsMenu();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        if (broadcastReceiver == null) {
            broadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {

                    // textView.append("\n" +intent.getExtras().get("coordinates"));
                    Log.d(TAG, "onResume broadcastReceiver NOT NULL");
                }
            };
        }
        
        in.thinktek.aayaa.tools.ReceiverCompat.registerNotExported(this, broadcastReceiver, new IntentFilter("location_update"));

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "onResume settingTheme " + String.valueOf(settingTheme));
        if (currentTheme != settingTheme) {
            Intent intent = getIntent();
            finish();
            startActivity(intent);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }

    public void initializeTabs(List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel) {
        adapter = new ViewPagerConversationGameAdapter(getSupportFragmentManager(), conversationGameId,
                isCreator, isClosed, listOfConversationsOtherPlayersModel,activityTitle);
        viewPager.setAdapter(adapter);

        ViewGroup vg = (ViewGroup) tabLayout.getChildAt(0);
        int tabsCount = vg.getChildCount();
        for (int j = 0; j < tabsCount; j++) {
            ViewGroup vgTab = (ViewGroup) vg.getChildAt(j);
            int tabChildsCount = vgTab.getChildCount();
            for (int i = 0; i < tabChildsCount; i++) {
                View tabViewChild = vgTab.getChildAt(i);
                if (tabViewChild instanceof TextView) {
                    ((TextView) tabViewChild).setTypeface(mTypefaceHeading);
                }
            }
        }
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
    public boolean onPrepareOptionsMenu(Menu menu) {
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId())
        {
            case android.R.id.home:{
                // add on result events
                finish(); /// Finish Activity
            }
            return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        //If Drawer is open, back key closes it
        finish();
        super.onBackPressed();
    }

    public void setSnackbar(final String message, String type) {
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

    private void initializeToolbar(int settingTheme) {
        Log.d(TAG, "initializeToolbar as actionBar");
        if (settingTheme == 0) {
            toolbar = findViewById(R.id.toolbar_black);
            Toolbar toolbarWhite = findViewById(R.id.toolbar_white);
            toolbar.setVisibility(View.VISIBLE);
            toolbarWhite.setVisibility(View.GONE);
            textViewAppTitle = findViewById(R.id.text_view_app_title_black);
            textViewAppSubTitle = findViewById(R.id.text_view_app_sub_title_black);
        } else {
            toolbar = findViewById(R.id.toolbar_white);
            Toolbar toolbarBlack = findViewById(R.id.toolbar_black);
            toolbar.setVisibility(View.VISIBLE);
            toolbarBlack.setVisibility(View.GONE);
            textViewAppTitle = findViewById(R.id.text_view_app_title_white);
            textViewAppSubTitle = findViewById(R.id.text_view_app_sub_title_white);
        }

        textViewAppTitle.setText(activityTitle);
        textViewAppTitle.setTypeface(mTypefaceHeading);
        textViewAppTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        textViewAppSubTitle.setVisibility(View.GONE);
        textViewAppSubTitle.setTypeface(mTypefaceHeading);
        textViewAppSubTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this,R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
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
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy ApplicationsActivity");
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
            Log.d(TAG, "onDestroy broadcastReceiver NOT NULL ApplicationsActivity");
        }
        USER_IS_ONLINE = 0;
        General.setResetUserOnline(this, "applications_activity");
        Log.d(TAG, "MainActivity setResetUserOnline");
    }

    private void scheduleNotify() {
        Log.d(TAG, "in scheduleNotify");
        Intent notificationIntent = new Intent(this, GpsService.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, 0, FIVE_MINUTES, pendingIntent);
        }
    }
}
