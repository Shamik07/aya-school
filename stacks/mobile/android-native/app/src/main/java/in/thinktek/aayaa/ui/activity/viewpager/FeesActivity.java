package in.thinktek.aayaa.ui.activity.viewpager;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_IS_ONLINE;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USE_NEW_APP_BAR_GRADIENTS;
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
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;

import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.viewPagerAdapter.ViewPagerFeesAdapter;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuardian;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.BaseStatusBar;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.CustomTypefaceSpan;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.GpsService;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ContributeActivity;
import in.thinktek.aayaa.ui.activity.DashboardActivity;
import in.thinktek.aayaa.ui.activity.LocateMyChildActivity;
import in.thinktek.aayaa.ui.activity.StudentActivity;
import in.thinktek.aayaa.ui.activity.WebActivity;
import in.thinktek.aayaa.ui.activity.list.ClientShamikActivity;
import in.thinktek.aayaa.ui.activity.list.EnquiriesMyActivity;
import in.thinktek.aayaa.ui.activity.list.HelpActivity;
import in.thinktek.aayaa.ui.activity.list.NoticesMyActivity;
import in.thinktek.aayaa.ui.activity.list.RequestsMyListActivity;
import in.thinktek.aayaa.ui.activity.list.StudentParentsListActivity;
import in.thinktek.aayaa.ui.activity.list.social.NewsYourArticlesActivity;
import in.thinktek.aayaa.ui.activity.list.social.discuss.DiscussMyActivity;
import in.thinktek.aayaa.ui.activity.start.LoginActivity;
import in.thinktek.aayaa.ui.activity.start.SettingsActivity;
import timber.log.Timber;

public class FeesActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener{
    
    private Toolbar toolbar;
    private BroadcastReceiver broadcastReceiver;

    public static final String TAG = FeesActivity.class.getSimpleName();
    private static final int FIVE_MINUTES = 1000 * 60 * 5; // 1000 * 60 * 5 = 5 mins;

    private TabLayout tabLayout;
    public ViewPager viewPager;
    ViewPagerFeesAdapter viewPagerFeesAdapter;
    
    private NavigationView navigationViewMenu;
    private DrawerLayout drawerLayout;
    private TextView textViewActivityTitle;
    private ActionBarDrawerToggle actionBarDrawerToggle;
    
    CoordinatorLayout coordinatorLayout;
    AppBarLayout appBarLayout;
    Snackbar snackbar;
    SharedPreferences sharedPreferences;

    private boolean pendingIntroAnimation;
    int studentId = 0;
    int currentTheme = 1;
    String type, activityTitle = "Fees";
    int pagerPosition = 0;
    Window window;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Timber.tag(TAG);
        int NumbOfTabs;
        window = this.getWindow();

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
        setContentView(R.layout.activity_base_1);

        coordinatorLayout = findViewById(R.id.root_layout);
        appBarLayout = findViewById(R.id.app_bar_layout);

        viewPager =  findViewById(R.id.view_pager);

        navigationViewMenu = findViewById(R.id.nav_view_left);
        navigationViewMenu.setCheckedItem(R.id.fees);

        pagerPosition = getIntent().getIntExtra("pager_position", 0);
        studentId = getIntent().getIntExtra("student_id", 0);
        type = getIntent().getStringExtra("type");
        activityTitle = getIntent().getStringExtra("activity_title");
        if(activityTitle == null){
            activityTitle = "Fees";
        }

        if(type == null){
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                type = "school";
                studentId = 0;
            }else{
                type = "student";
                studentId = 0;
            }
        }

        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        Log.d(TAG, "Pager Position is " + String.valueOf(pagerPosition));
        Log.d(TAG, "student_id is " + String.valueOf(studentId));
        Log.d(TAG, "type is " + type);

        //Initializing the tablayout
        tabLayout = findViewById(R.id.tab_layout);
        tabLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        tabLayout.setupWithViewPager(viewPager);

        if (viewPager != null) {
            switch (USER_SUB_ACCOUNT_TYPE) {
                case "Student":
                case "MaleStudent":
                case "FemaleStudent":
                case "MaleStudentSr":
                case "FemaleStudentSr":
                case "Guardian":
                case "GuardianTypeA":
                case "GuardianTypeB":{
                    CharSequence Titles[] = {"Pending", "Paid"};
                    NumbOfTabs = 2;
                    initializeTabs(Titles, NumbOfTabs, type, studentId);
                    tabLayout.setTabGravity(TabLayout.GRAVITY_CENTER);
                    tabLayout.setTabMode(TabLayout.MODE_FIXED);
                }
                break;
                case "SchoolAdmin": {
                    if(type.equalsIgnoreCase("student")){
                        CharSequence Titles[] = {"Pending", "Paid"};
                        NumbOfTabs = 2;
                        initializeTabs(Titles, NumbOfTabs, type, studentId);
                        tabLayout.setTabGravity(TabLayout.GRAVITY_CENTER);
                        tabLayout.setTabMode(TabLayout.MODE_FIXED);
                    }else{
                        CharSequence Titles[] = {"Pending", "Paid", "Fees", "Yearly Fees", "Students"};
                        NumbOfTabs = 5;
                        initializeTabs(Titles, NumbOfTabs, type, studentId);
                        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
                        tabLayout.setTabMode(TabLayout.MODE_SCROLLABLE);
                    }
                }
                break;
                case "Restart": {
                    //setTheme(R.style.GuestTheme);
                    Log.d(TAG, "Restart FORCED");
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
                    Log.d(TAG, "Restart DEFAULTED");
                    Intent i = getBaseContext().getPackageManager()
                            .getLaunchIntentForPackage(getBaseContext().getPackageName());
                    if (i != null) {
                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    }
                    startActivity(i);
                }
                break;
            }
        }

        viewPager.setCurrentItem(pagerPosition, true);
        
        navigationViewMenu = findViewById(R.id.nav_view_left);

        initializeNavigationMenu();

        initializeDrawer();

        drawerLayout = findViewById(R.id.drawer_layout);
        drawerLayout.setStatusBarBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));

        tabLayout.setSelectedTabIndicatorColor(ContextCompat.getColor(this, 
                ColorProvider.ColorTabScroller(USER_SUB_ACCOUNT_TYPE)));
        tabLayout.setTabTextColors(ContextCompat.getColor(this, 
                ColorProvider.ColorTabScrollerTextUnSelected(USER_SUB_ACCOUNT_TYPE)), 
                ContextCompat.getColor(this, ColorProvider.ColorTabScroller(USER_SUB_ACCOUNT_TYPE)));

        navigationViewMenu.setNavigationItemSelectedListener(this);

        actionBarDrawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close) {

            @Override
            public void onDrawerClosed(View drawerView) {
                // Code here will be triggered once the drawer closes as we dont want anything to happen so we leave this blank
                Log.d(TAG, "Drawer Closed");
                super.onDrawerClosed(drawerView);
            }

            @Override
            public void onDrawerOpened(View drawerView) {
                // Code here will be triggered once the drawer open as we dont want anything to happen so we leave this blank
                if (drawerView.getId() == R.id.nav_view_left) {
                    if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                        RecyclerView recyclerView = (RecyclerView)navigationViewMenu.getChildAt(0);
                        LinearLayoutManager layoutManager = (LinearLayoutManager)recyclerView.getLayoutManager();
                        //layoutManager.scrollToPositionWithOffset(14, 0);


                        RecyclerView.SmoothScroller smoothScroller = new LinearSmoothScroller(drawerView.getContext()) {
                            @Override protected int getVerticalSnapPreference() {
                                return LinearSmoothScroller.SNAP_TO_START;
                            }
                        };
                        smoothScroller.setTargetPosition(8);
                        layoutManager.startSmoothScroll(smoothScroller);
                    }
                }
                Log.d(TAG, "Drawer Opened");
                super.onDrawerOpened(drawerView);
            }
        };

        //Setting the actionbarToggle to drawer layout
        drawerLayout.addDrawerListener(actionBarDrawerToggle);

        //calling sync state is necessary or else your hamburger icon wont show up
        actionBarDrawerToggle.syncState();

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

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

        navigationViewMenu.setCheckedItem(R.id.fees);
        tabLayout.setTabGravity(TabLayout.GRAVITY_CENTER);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false);
        if (gpsRecord) {
            if (!runtime_permissions()) {
                Intent i = new Intent(getApplicationContext(), GpsService.class);
                startService(i);
                Log.d(TAG, "!runtime_permissions");
                scheduleNotify();
            }
        } else {
            Intent i = new Intent(getApplicationContext(), GpsService.class);
            stopService(i);
        }
        USER_IS_ONLINE = 1;
        General.setResetUserOnline(this, "fees_activity");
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
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            Log.d(TAG, "runtime_permissions TRUE");
            return true;
        }
        Log.d(TAG, "runtime_permissions FALSE");
        return false;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            Log.d(TAG, "onRequestPermissionsResult 100 ");
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false);
                if (gpsRecord) {
                    if (!runtime_permissions()) {
                        Intent i = new Intent(getApplicationContext(), GpsService.class);
                        startService(i);
                        Log.d(TAG, "!runtime_permissions ");
                    }
                } else {
                    Intent i = new Intent(getApplicationContext(), GpsService.class);
                    stopService(i);
                }
            } else {
                runtime_permissions();
                Log.d(TAG, "onRequestPermissionsResult else ");
            }
        }
    }

    @Override
    public void supportInvalidateOptionsMenu() {
        super.supportInvalidateOptionsMenu();
    }

    private void initializeNavigationMenu() {
        navigationViewMenu.getMenu().clear();
        switch (USER_ACCOUNT_TYPE.toLowerCase()) {
            case "student": {
                General.setStudentNavigationHeader(navigationViewMenu,this);
            }break;

            case "teacher":{
                General.setTeacherNavigationHeader(navigationViewMenu,this);
            }break;

            case "guardian":{
                General.setGuardianNavigationHeader(navigationViewMenu,this);
            }break;

            case "staff": {
                General.setStaffNavigationHeader(navigationViewMenu,this);
            }break;

            case "principal": {
                General.setPrincipalNavigationHeader(navigationViewMenu,this);
            }break;

            case "exstudent":{
                General.setExStudentNavigationHeader(navigationViewMenu,this);
            }break;

            case "guest":{
                General.setGuestNavigationHeader(navigationViewMenu,this);
            }break;

            case "schooladmin": {
                General.setSchoolAdminNavigationHeader(navigationViewMenu,this);
            }break;

            case "main": {
                General.setMainNavigationHeader(navigationViewMenu,this);
            }break;

            case "trustee": {
                General.setTrusteeNavigationHeader(navigationViewMenu,this);
            }break;
        }

        navigationViewToApplyFontTo(navigationViewMenu);
    }

    private void navigationViewToApplyFontTo(NavigationView navigationView) {
        Menu m = navigationView.getMenu();
        for (int i = 0; i < m.size(); i++) {
            MenuItem mi = m.getItem(i);

            //for applying a font to subMenu ...
            SubMenu subMenu = mi.getSubMenu();
            if (subMenu != null && subMenu.size() > 0) {
                for (int j = 0; j < subMenu.size(); j++) {
                    MenuItem subMenuItem = subMenu.getItem(j);
                    applyFontToMenuItem(subMenuItem);
                }
            }

            //the method to apply font
            applyFontToMenuItem(mi);
        }
    }

    private void applyFontToMenuItem(MenuItem mi) {
        Typeface font;
        font = mTypefaceHeading;
        SpannableString mNewTitle = new SpannableString(mi.getTitle());
        mNewTitle.setSpan(new CustomTypefaceSpan("", font), 0, mNewTitle.length(), 
                Spannable.SPAN_INCLUSIVE_INCLUSIVE);
        mi.setTitle(mNewTitle);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }

    public void initializeTabs(CharSequence[] titles, int numOfTabs, String type, int studentId) {
        viewPagerFeesAdapter = new ViewPagerFeesAdapter(getSupportFragmentManager(), titles, numOfTabs, type, studentId);
        viewPager.setAdapter(viewPagerFeesAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate default empty menu // All menus are made by fragments
        //getMenuInflater().inflate(R.menu.menu_assign_frag, menu);
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        Log.v(TAG, "onPrepareOptionsMenu called!");
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        //CoordinatorLayout.LayoutParams layoutParams = (CoordinatorLayout.LayoutParams) mFab.getLayoutParams();
        //ScrollAwareFABBehavior fabBehavior = ((ScrollAwareFABBehavior) layoutParams.getBehavior());
        //fabBehavior.setEnabled(false);
        //return false;

        //Check to see which item was being clicked and perform appropriate action
        switch (item.getItemId()) {
            //Replacing the main content with ContentFragment Which is our Inbox View;

            case R.id.home:{
                Intent intentHome = new Intent(this, MainActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentHome.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentHome);
                finish();
            }return true;

            case R.id.library:{
                Intent intent = new Intent(this, LibraryActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }return true;

            case R.id.manage_users:{
                Intent intentManageUsers = new Intent(this, ManageUsers.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentManageUsers.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentManageUsers);
                finish();
            }return true;

            case R.id.app_structure: {
                Intent intentAppStructure = new Intent(this, AppStructureActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentAppStructure.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentAppStructure);
                finish();
            }return true;

            case R.id.manage_social: {
                Intent intentSocial = new Intent(this, SocialActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentSocial.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentSocial);
                finish();
            }
            return true;

            case R.id.manage_content:{
                Intent intentManageContent = new Intent(this, ManageContentActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentManageContent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentManageContent);
                finish();
            }return true;

            case R.id.manage_subscriptions:{
                Intent intentManageSubscriptions = new Intent(this, ManageSubscriptions.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentManageSubscriptions.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentManageSubscriptions);
                finish();
            }return true;

            case R.id.client_requests:{
                Intent intentClientRequests = new Intent(this, ClientRequests.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentClientRequests.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentClientRequests);
                finish();
            }return true;

            case R.id.manage_schools:{
                Intent intentManageSchools = new Intent(this, ManageSchools.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentManageSchools.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentManageSchools);
                finish();
            }return true;

            case R.id.manage_vacancies:{
                Intent intentManageVacancies = new Intent(this, ManageVacancies.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentManageVacancies.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentManageVacancies);
                finish();
            }return true;

            case R.id.review_flagged_discuss:{
                Intent intentReviewDiscuss = new Intent(this, ReviewDiscuss.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentReviewDiscuss.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentReviewDiscuss);
                finish();
            }return true;

            case R.id.assignment:
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Student":
                    case "MaleStudent":
                    case "FemaleStudent":
                    case "MaleStudentSr":
                    case "FemaleStudentSr": {
                        viewPager.setCurrentItem(2, true);
                    }
                    break;

                    case "Teacher":
                    case "TeacherTypeA":
                    case "TeacherTypeB": {
                        viewPager.setCurrentItem(3, true);
                    }
                    break;

                    case "Guardian":
                    case "GuardianTypeA": {
                        viewPager.setCurrentItem(2, true);
                    }
                    break;

                    case "GuardianTypeB": {
                        viewPager.setCurrentItem(1, true);
                    }
                    break;

                    default:
                        viewPager.setCurrentItem(2, true);
                        break;
                }
                return true;

            case R.id.news:{
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Student":
                    case "MaleStudent":
                    case "FemaleStudent":
                    case "MaleStudentSr":
                    case "FemaleStudentSr": {
                        Intent intentNews = new Intent(this, NewsYourArticlesActivity.class);
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        startActivity(intentNews);
                    }
                    break;

                    case "Teacher":
                    case "TeacherTypeA":
                    case "TeacherTypeB": {
                        viewPager.setCurrentItem(7, true);
                    }
                    break;

                    case "Staff":
                    case "StaffTypeA":
                    case "StaffTypeB":
                    case "StaffTypeC":
                    case "StaffTypeD": {
                        viewPager.setCurrentItem(6, true);
                    }
                    break;

                    case "Guardian":
                    case "GuardianTypeA": {
                        viewPager.setCurrentItem(4, true);
                    }
                    break;

                    case "GuardianTypeB": {
                        viewPager.setCurrentItem(10, true);
                    }
                    break;

                    case "ExStudent":
                    case "ExStudentMale":
                    case "ExStudentFemale": {
                        viewPager.setCurrentItem(2, true);
                    }
                    break;

                    case "Principal": {
                        viewPager.setCurrentItem(6, true);
                    }
                    break;
                }
            }return true;

            case R.id.evaluate:{
                switch (USER_ACCOUNT_TYPE.toLowerCase()) {
                    case "student":{
                        Intent intentEvaluate = new Intent(this, EvaluateDetailsActivity.class);
                        intentEvaluate.putExtra("type","view");
                        intentEvaluate.putExtra("activity_title",USER_NAME);
                        intentEvaluate.putExtra("select_id",USER_ACCOUNT_ID);
                        intentEvaluate.putExtra("type","student");
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentEvaluate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentEvaluate);
                    }
                    break;

                    case "teacher":{
                        Intent intentEvaluate = new Intent(this, EvaluateDetailsActivity.class);
                        intentEvaluate.putExtra("type","view");
                        intentEvaluate.putExtra("activity_title",USER_NAME);
                        intentEvaluate.putExtra("select_id",USER_ACCOUNT_ID);
                        intentEvaluate.putExtra("type","teacher");
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentEvaluate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentEvaluate);
                    }break;

                    case "staff":{
                        viewPager.setCurrentItem(6, true);
                    }
                    break;

                    case "guardian":{
                        Intent intentEvaluate = new Intent(this, EvaluateDetailsActivity.class);
                        Gson gson = new Gson();
                        String registrationAccountGuardianString =
                                sharedPreferences.getString("registration_account_guardian", "default");
                        final RegistrationAccountGuardian registrationAccountGuardian =
                                gson.fromJson(registrationAccountGuardianString, RegistrationAccountGuardian.class);

                        intentEvaluate.putExtra("type","view");
                        intentEvaluate.putExtra("activity_title",""+registrationAccountGuardian.getStudentName());
                        intentEvaluate.putExtra("select_id",USER_ACCOUNT_ID);
                        intentEvaluate.putExtra("type","student");
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentEvaluate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentEvaluate);
                    }
                    break;

                    case "schooladmin":{
                        Intent intentEvaluate = new Intent(this, EvaluateActivity.class);
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentEvaluate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentEvaluate);
                        finish();
                    }break;
                }
            }return true;

            case R.id.result:{
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_ACCOUNT_TYPE.toLowerCase()) {
                    case "student":{
                        Intent intentResult = new Intent(this, ExamSectionActivity.class);
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentResult.putExtra("pager_position",2);
                        intentResult.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentResult);
                        finish();
                    }break;

                    case "guardian":{
                        viewPager.setCurrentItem(8, true);
                    }break;

                    case "principal": {
                        viewPager.setCurrentItem(10, true);
                    }break;

                    case "exstudent":{
                        viewPager.setCurrentItem(0, true);
                    }break;
                }
            }return true;

            case R.id.contacts:{
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Trustee":
                    case "SchoolAdmin": {
                        Intent intentSchoolContacts = new Intent(this, SchoolUsersActivity.class);
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentSchoolContacts.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentSchoolContacts);
                        finish();
                    }
                    return true;

                    default:{
                        Intent intentSocial = new Intent(this, SocialActivity.class);
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentSocial.putExtra("pager_position",2);
                        intentSocial.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentSocial);
                        finish();
                    }return true;
                }
            }

            case R.id.chat:
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Student":
                    case "MaleStudent":
                    case "FemaleStudent":
                    case "MaleStudentSr":
                    case "FemaleStudentSr": {
                        Intent intentSocial = new Intent(this, SocialActivity.class);
                        drawerLayout.closeDrawer(navigationViewMenu, true);
                        intentSocial.putExtra("pager_position",1);
                        intentSocial.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentSocial);
                        finish();
                    }
                    break;

                    case "ExStudent":
                    case "ExStudentMale":
                    case "ExStudentFemale": {
                        viewPager.setCurrentItem(1, true);
                    }
                    break;

                    case "Teacher":
                    case "TeacherTypeA": {
                        viewPager.setCurrentItem(13, true);
                    }
                    break;

                    case "TeacherTypeB": {
                        viewPager.setCurrentItem(10, true);
                    }
                    break;

                    case "Staff":
                    case "StaffTypeA":
                    case "StaffTypeB":
                    case "StaffTypeC":
                    case "StaffTypeD": {
                        viewPager.setCurrentItem(8, true);
                    }
                    break;

                    case "Guardian":
                    case "GuardianTypeA": {
                        viewPager.setCurrentItem(6, true);
                    }
                    break;

                    case "GuardianTypeB": {
                        viewPager.setCurrentItem(4, true);
                    }
                    break;

                    case "Principal": {
                        viewPager.setCurrentItem(7, true);
                    }
                    break;

                    default:
                        viewPager.setCurrentItem(12, true);
                        break;
                }
                return true;

            case R.id.discuss:{
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                Intent intentDiscussMy = new Intent(this, DiscussMyActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                startActivity(intentDiscussMy);
            }return true;

            case R.id.notifications:{
                Intent intentNotifications = new Intent(this, MainActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentNotifications.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                switch (USER_ACCOUNT_TYPE.toLowerCase()) {
                    case "student": {
                        intentNotifications.putExtra("pager_position",4);
                    }break;

                    case "teacher": {
                        intentNotifications.putExtra("pager_position",2);
                    }break;

                    case "guardian": {
                        intentNotifications.putExtra("pager_position",2);
                    }break;

                    case "staff": {
                        intentNotifications.putExtra("pager_position",2);
                    }break;

                    case "principal": {
                        intentNotifications.putExtra("pager_position",2);
                    }break;

                    case "exstudent": {
                        intentNotifications.putExtra("pager_position",2);
                    }break;

                    case "schooladmin": {
                        intentNotifications.putExtra("pager_position",2);
                    }break;
                }
                startActivity(intentNotifications);
                finish();
            }return true;

            case R.id.workflow:{
                Intent intentWorkflow = new Intent(this, WorkflowActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentWorkflow.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentWorkflow);
                finish();
            }return true;

            case R.id.work: {
                Intent intentWork = new Intent(this, WorkflowActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentWork.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intentWork.putExtra("pager_position", 0);
                startActivity(intentWork);
                finish();
            }return true;

            case R.id.assign:
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Teacher":
                    case "TeacherTypeA": {
                        viewPager.setCurrentItem(9, true);
                    }
                    break;

                    case "TeacherTypeB": {
                        viewPager.setCurrentItem(6, true);
                    }
                    break;

                    case "Staff":
                    case "StaffTypeA":
                    case "StaffTypeB":
                    case "StaffTypeC":
                    case "StaffTypeD": {
                        viewPager.setCurrentItem(1, true);
                    }
                    break;

                    case "Principal": {
                        viewPager.setCurrentItem(2, true);
                    }
                    break;

                    default:
                        viewPager.setCurrentItem(9, true);
                        break;
                }
                
                return true;

            case R.id.plan:
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Teacher":
                    case "TeacherTypeA": {
                        viewPager.setCurrentItem(10, true);
                    }
                    break;

                    case "TeacherTypeB": {
                        viewPager.setCurrentItem(10, true);
                    }
                    break;

                    case "Staff":
                    case "StaffTypeA":
                    case "StaffTypeB":
                    case "StaffTypeC":
                    case "StaffTypeD": {
                        viewPager.setCurrentItem(2, true);
                    }
                    break;

                    case "Principal": {
                        viewPager.setCurrentItem(3, true);
                    }
                    break;

                    default:
                        viewPager.setCurrentItem(10, true);
                        break;
                }
                
                return true;

            case R.id.attendance:{
                Intent intentAttendance = new Intent(this, AttendanceActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentAttendance.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentAttendance);
                finish();
            }return true;



            case R.id.teachers:
                supportInvalidateOptionsMenu();  // Force Options menu to refresh
                drawerLayout.closeDrawer(navigationViewMenu, true);
                switch (USER_SUB_ACCOUNT_TYPE) {
                    case "Principal": {
                        viewPager.setCurrentItem(12, true);
                    }
                    break;

                    default:
                        viewPager.setCurrentItem(0, true);
                        break;
                }
                
                return true;

            /*
            case R.id.enquire:
                Intent intentEnquire = new Intent(this, EnquiriesMyActivity.class);
                //String urlAayaa = "http://www.aayaa.in";
                // intentSettings.putExtra("URL",urlAayaa);
                drawerLayout.closeDrawers();
                startActivity(intentEnquire);
                //finish();
                return true;
            */

            case R.id.hr: {
                Intent intentHr = new Intent(this, RequestsMyListActivity.class);
                intentHr.putExtra("request_type", "my_hr_requests");
                drawerLayout.closeDrawers();
                startActivity(intentHr);
            }
            return true;

            case R.id.notify: {
                Intent intentNotify = new Intent(this, NoticeActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentNotify.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentNotify);
                finish();
            }
            return true;

            case R.id.settings: {
                Intent intentSettings = new Intent(this, SettingsActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentSettings);
            }
            return true;

            case R.id.school:{
                Intent intentSchool = new Intent(this, SchoolActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentSchool.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentSchool);
                finish();
            }return true;

            case R.id.salaries:{
                Intent intentSalaries = new Intent(this, FinancesActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentSalaries.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentSalaries);
                finish();
            }return true;

            case R.id.billing:{
                Intent intentBilling = new Intent(this, BillingActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentBilling.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentBilling);
                finish();
            }return true;


            case R.id.school_users:
                Intent intentSchoolUsers = new Intent(this, SchoolUsersActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentSchoolUsers.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentSchoolUsers);
                finish();
                return true;

            case R.id.school_structure:
                Intent intentSchoolStructure = new Intent(this, SchoolStructureActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentSchoolStructure.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentSchoolStructure);
                finish();
                return true;

            case R.id.principal:{
                Intent intentPrincipal = new Intent(this, RequestsMyListActivity.class);
                intentPrincipal.putExtra("activity_title", "My principal requests");
                intentPrincipal.putExtra("request_type", "my_principal_requests");
                drawerLayout.closeDrawers();
                startActivity(intentPrincipal);
            }return true;

            case R.id.supervisor:{
                Intent intentSupervisor = new Intent(this, RequestsMyListActivity.class);
                intentSupervisor.putExtra("activity_title", "My supervisor requests");
                intentSupervisor.putExtra("request_type", "my_supervisor_requests");
                drawerLayout.closeDrawers();
                startActivity(intentSupervisor);
            }return true;

            case R.id.parent:{
                Intent intentParent = new Intent(this, StudentParentsListActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentParent);
            }return true;

            case R.id.student:{
                Intent intentStudent = new Intent(this, StudentActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentStudent);
            }return true;

            case R.id.locate_my_child:{
                Intent intentLocateMyChild = new Intent(this, LocateMyChildActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentLocateMyChild);
            }return true;

            case R.id.notices:{
                Intent intentNotices = new Intent(this, NoticesMyActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                startActivity(intentNotices);
            }return true;

            case R.id.locate_student:{
                Intent intentLocateStudent = new Intent(this, LocateStudentListActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentLocateStudent);
            }return true;

            case R.id.medical_emergency:{
                Intent intentMedicalEmergency = new Intent(this, MedicalEmergencyListActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentMedicalEmergency.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentMedicalEmergency);
                finish();
            }return true;

            case R.id.class_teacher: {
                Intent intentClassTeacher = new Intent(this, RequestsMyListActivity.class);
                intentClassTeacher.putExtra("activity_title", "My class teacher requests");
                intentClassTeacher.putExtra("request_type", "my_class_teacher_requests");
                drawerLayout.closeDrawers();
                startActivity(intentClassTeacher);
            }return true;

            /*
            case R.id.councilor:
                Intent intentCouncilor = new Intent(this, CouncilorActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentCouncilor);
                return true;
            */

            case R.id.shamik: {
                Intent intentShamik = new Intent(this, ClientShamikActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentShamik);
            }
            return true;

            case R.id.version: {
            }return true;

            case R.id.dashboard: {
                Intent intentDashboard = new Intent(this, DashboardActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentDashboard);
            }
            return true;

            case R.id.timetable: {
                Intent intentTimetable = new Intent(this, TimetableActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentTimetable.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentTimetable);
                finish();
            }
            return true;

            case R.id.fees: {
                supportInvalidateOptionsMenu();
                drawerLayout.closeDrawer(navigationViewMenu, true);
            }
            return true;

            case R.id.social: {
                Intent intentSocial = new Intent(this, SocialActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentSocial.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentSocial);
                finish();
            }
            return true;

            case R.id.vacancies: {
                Intent intentVacancies = new Intent(this, VacanciesActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentVacancies.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentVacancies);
                finish();
            }
            return true;

            case R.id.enquiries: {
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                    Intent intentEnquiries = new Intent(this, EnquiriesActivity.class);
                    drawerLayout.closeDrawer(navigationViewMenu, true);
                    intentEnquiries.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intentEnquiries);
                    finish();
                }else{
                    Intent intentEnquiries = new Intent(this, EnquiriesMyActivity.class);
                    drawerLayout.closeDrawers();
                    startActivity(intentEnquiries);
                }
            }return true;

            case R.id.holidays: {
                Intent intentHoliday = new Intent(this, HolidaysActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentHoliday.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentHoliday);
                finish();
            }
            return true;

            case R.id.exam_section: {
                Intent intentExamSection = new Intent(this, ExamSectionActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentExamSection.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentExamSection);
                finish();
            }
            return true;

            case R.id.exam_center: {
                Intent intentExamSection = new Intent(this, ExamSectionActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentExamSection.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentExamSection);
                finish();
            }
            return true;

            case R.id.desk: {
                Intent intentExamSection = new Intent(this, DeskActivity.class);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                intentExamSection.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentExamSection);
                finish();
            }
            return true;

            case R.id.help:{
                Intent intentHelp = new Intent(this, HelpActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentHelp);
            }return true;

            case R.id.contribute:{
                Intent intentContribute = new Intent(this, ContributeActivity.class);
                drawerLayout.closeDrawers();
                startActivity(intentContribute);
            }return true;

            case R.id.switch_accounts:{
                Intent intentSwitchAccounts = new Intent(this, LoginActivity.class);
                intentSwitchAccounts.putExtra("switch", true);
                intentSwitchAccounts.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                drawerLayout.closeDrawers();
                startActivity(intentSwitchAccounts);
                finish();
            }return true;

            case R.id.exit:{
                drawerLayout.closeDrawers();
                finish();
                moveTaskToBack(true);
            }return true;

            case R.id.logout:{
                Intent intentLogout = new Intent(this, LoginActivity.class);
                intentLogout.putExtra("logout_is", true);
                intentLogout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                drawerLayout.closeDrawer(navigationViewMenu, true);
                startActivity(intentLogout);
                finish();
            }return true;

            case R.id.aayaa:{
                Intent intentAayaa = new Intent(this, WebActivity.class);
                String urlAayaa = AppConstants.WEB_HOME_URL;
                intentAayaa.putExtra("URL", urlAayaa);
                drawerLayout.closeDrawers();
                startActivity(intentAayaa);
            }return true;

            case R.id.thinktek:{
                Intent intentThinktek = new Intent(this, WebActivity.class);
                String urlThinktek = "http://www.thinktek.in";
                intentThinktek.putExtra("URL", urlThinktek);
                drawerLayout.closeDrawers();
                startActivity(intentThinktek);
            }return true;

            default:
                Toast.makeText(getApplicationContext(), "Somethings Wrong", Toast.LENGTH_SHORT).show();
                drawerLayout.closeDrawers();
                return true;
        }
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        //If Drawer is open, back key closes it
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return;
        }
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
            textViewActivityTitle = findViewById(R.id.text_view_app_title_black);
        } else {
            toolbar =  findViewById(R.id.toolbar_white);
            Toolbar toolbarBlack = findViewById(R.id.toolbar_black);
            toolbar.setVisibility(View.VISIBLE);
            toolbarBlack.setVisibility(View.GONE);
            textViewActivityTitle = findViewById(R.id.text_view_app_title_white);
        }

        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        if(settingTheme == 1 && USE_NEW_APP_BAR_GRADIENTS){
            BaseStatusBar baseStatusBar = findViewById(R.id.base_status_bar);
            baseStatusBar.setVisibility(View.VISIBLE);
            baseStatusBar.setBackground(ContextCompat.getDrawable(this,ColorProvider.ColorAppbarGradients(USER_SUB_ACCOUNT_TYPE)));

            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(ContextCompat.getColor(this, android.R.color.transparent));

            toolbar.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
            appBarLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.ColorAppbarGradients(USER_SUB_ACCOUNT_TYPE)));
        }else{
            toolbar.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
            appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        }

        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
            if(type.equalsIgnoreCase("student")){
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
                textViewActivityTitle.setText(activityTitle);
            }else{
                setSupportActionBar(toolbar);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setDisplayShowTitleEnabled(false);
                }
                textViewActivityTitle.setText("Fees");
            }
        }else{
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayShowTitleEnabled(false);
            }
            textViewActivityTitle.setText(activityTitle);
        }
    }

    private void initializeDrawer() {
        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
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
        navigationViewMenu.setCheckedItem(R.id.fees);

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
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
            Log.d(TAG, "onDestroy broadcastReceiver NOT NULL");
        }
        USER_IS_ONLINE = 0;
        General.setResetUserOnline(this,"fees_activity");
        Log.d(TAG, "setResetUserOnline");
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
