package in.thinktek.aayaa.ui.activity.list;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.STICKY_HEADER_ELEVATION;
import static in.thinktek.aayaa.tools.AppConstants.USER_IS_ONLINE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.General.isNetworkAvailable;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.SearchManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.appindexing.Action;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.appindexing.builders.Actions;
import com.wang.avi.AVLoadingIndicatorView;

import eu.davidea.flexibleadapter.common.SmoothScrollLinearLayoutManager;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.service.DatabaseRequestsService;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.GpsService;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewRequestActivity;
import in.thinktek.aayaa.ui.activity.list.kids.KidsPhotosActivity;

public class RequestsMyListActivity extends AppCompatActivity implements SearchView.OnQueryTextListener,
        AppFlexibleAdapter.OnUpdateListener{

    public static final String TAG = RequestsMyListActivity.class.getSimpleName();

    private BroadcastReceiver broadcastReceiver;
    private static final int FIVE_MINUTES = 1000 * 60 * 5; // 1000 * 60 * 5 = 5 mins;
    private static final int REQUEST_CREATE_REQUEST = 22;

    private Toolbar toolbar;
    private SharedPreferences sharedPreferences;
    private TextView textViewActivityTitle;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private String activityTitle;
    private RelativeLayout relativeLayoutContainerMainContent;
    private SearchView searchView;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    public RecyclerView recyclerView;
    public ImageView imageViewInstruct;
    public TextView textViewInstruct;
    public DatabaseRequestsService databaseRequestsService;
    int currentTheme = 1, selectId = 0;
    private boolean pendingIntroAnimation;
    FloatingActionButton fabSend, fabDivisionImages;
    String requestType = "my_principal_requests";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr":{
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr":{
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
            case "Trustee": {
                setTheme(R.style.Trustee);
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
        setContentView(R.layout.activity_base_2_list);

        databaseRequestsService = new DatabaseRequestsService();
        
        activityTitle = getIntent().getStringExtra("activity_title");
        requestType = getIntent().getStringExtra("request_type");

        Log.d(TAG, "activity_title - "+activityTitle);
        Log.d(TAG, "request_type - "+requestType);

        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        coordinatorLayout = findViewById(R.id.root_layout);
        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorBackground()));

        relativeLayoutContainerMainContent = findViewById(R.id.relative_layout_container);

        appBarLayout = findViewById(R.id.app_bar_layout);

        avLoadingIndicatorView = findViewById(R.id.avi_loading);
        recyclerView = findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseRequestsService.getDatabaseList(), this);

        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        fabSend = findViewById(R.id.fab_button_1);
        fabDivisionImages = findViewById(R.id.fab_button_2);

        swipeRefreshLayout.setEnabled(true);
        textViewInstruct = findViewById(R.id.text_view_instruct);
        imageViewInstruct = findViewById(R.id.image_view_instruct);
        textViewInstruct.setVisibility(View.VISIBLE);
        imageViewInstruct.setVisibility(View.GONE);

        avLoadingIndicatorView.setIndicator(LOADING_INDICATOR_TYPE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);
        avLoadingIndicatorView.show();
        avLoadingIndicatorView.animate();
        avLoadingIndicatorView.setIndicatorColor(ContextCompat.getColor(avLoadingIndicatorView.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        swipeRefreshLayout.setDistanceToTriggerSync(390);
        swipeRefreshLayout.setEnabled(true);
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(
                ColorProvider.ColorSwipeRefreshBackground());
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_purple, android.R.color.holo_blue_light,
                android.R.color.holo_green_light, android.R.color.holo_orange_light);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                initializeRecyclerView(swipeRefreshLayout,true,avLoadingIndicatorView);
            }
        });

        fabSend.setImageResource(R.drawable.ic_add_white_24dp);
        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), CreateEditViewRequestActivity.class);
                intent.putExtra("type","create");
                intent.putExtra("request_type",requestType);
                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivityForResult(intent,REQUEST_CREATE_REQUEST);
            }
        });

        if(requestType.equalsIgnoreCase("my_class_teacher_requests")){
            fabDivisionImages.show();
        }else{
            fabDivisionImages.hide();
        }

        fabDivisionImages.setSize(FloatingActionButton.SIZE_MINI);
        fabDivisionImages.setImageResource(R.drawable.ic_photo_album_white_24dp);
        fabDivisionImages.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDivisionImages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentPhotos = new Intent(recyclerView.getContext(), KidsPhotosActivity.class);
                intentPhotos.putExtra("activity_title", "Photos");
                startActivity(intentPhotos);
            }
        });

        if(getSupportActionBar() != null){
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this,R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false);
        if (gpsRecord) {
            if (!runtime_permissions()) {
                Intent i = new Intent(getApplicationContext(), GpsService.class);
                startService(i);
                Log.d(TAG, "!runtime_permissions RequestsMyListActivity");
                scheduleNotify();
            }
        } else {
            Intent i = new Intent(getApplicationContext(), GpsService.class);
            stopService(i);
        }
        USER_IS_ONLINE = 1;
        General.setResetUserOnline(this, "requests_my_activity");

        adapter.expandItemsAtStartUp()
                .setAutoCollapseOnExpand(true)
                .setMinCollapsibleLevel(1)
                .setAutoScrollOnExpand(true)
                .setAnimateToLimit(Integer.MAX_VALUE)
                .setNotifyMoveOfFilteredItems(true)
                .setNotifyChangeOfUnfilteredItems(true)
                .setAnimationOnReverseScrolling(true);

        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(false);
        recyclerView.setLayoutManager(createNewLinearLayoutManager());
        adapter.setLongPressDragEnabled(false);
        adapter.setDisplayHeadersAtStartUp(true);
        adapter.setStickyHeaders(true);
        adapter.setStickyHeaderElevation(STICKY_HEADER_ELEVATION);

        initializeRecyclerView(swipeRefreshLayout,false, avLoadingIndicatorView);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_CREATE_REQUEST: {
                    setSnackbar("Request created successfully !","confirm");
                }break;
            }
        }else {
            if (requestCode == REQUEST_CREATE_REQUEST) {
                setSnackbar("Request not created","info");
            }
        }
    }

    protected LinearLayoutManager createNewLinearLayoutManager() {
        return new SmoothScrollLinearLayoutManager(this);
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout,
                                        Boolean updateDatabase,
                                        AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(this)) {
            if (isOnline()) {
                databaseRequestsService.createRequestsDatabase(swipeRefreshLayout,requestType,selectId,
                        updateDatabase, this, adapter, coordinatorLayout,textViewInstruct,
                        imageViewInstruct, true,avLoadingIndicatorView);
            } else {
                databaseRequestsService.createRequestsDatabase(swipeRefreshLayout,requestType,selectId,
                        updateDatabase, this, adapter, coordinatorLayout,textViewInstruct,
                        imageViewInstruct, false,avLoadingIndicatorView);
                noInternetError();
            }
        } else {
            databaseRequestsService.createRequestsDatabase(swipeRefreshLayout,requestType,selectId,
                    updateDatabase, this, adapter, coordinatorLayout,textViewInstruct,
                    imageViewInstruct, false,avLoadingIndicatorView);
            noInternetError();
        }
    }

    private boolean runtime_permissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            Log.d(TAG, "runtime_permissions TRUE A");
            return true;
        }
        Log.d(TAG, "runtime_permissions FALSE RequestsMyListActivity");
        return false;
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

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 15){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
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
        relativeLayoutContainerMainContent.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(500);
    }

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        Log.v(TAG, "onCreateOptionsMenu called!");
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_just_search_white, menu);

        //Associate searchable configuration with the SearchView
        SearchManager searchManager = (SearchManager) this.getSystemService(Context.SEARCH_SERVICE);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
        searchView.setInputType(InputType.TYPE_TEXT_VARIATION_FILTER);
        searchView.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        searchView.setQueryHint(getString(R.string.action_search));
        if (searchManager != null) {
            searchView.setSearchableInfo(searchManager.getSearchableInfo(this.getComponentName()));
        }
        searchView.setOnQueryTextListener(this);

        if (currentTheme == 0) {
            searchItem.setIcon(ContextCompat.getDrawable(this,R.drawable.ic_search_grey_800_24dp));
        }else{
            searchItem.setIcon(ContextCompat.getDrawable(this,R.drawable.ic_search_white_24dp));
        }

        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHintTextColor(ContextCompat.getColor(searchEditText.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        searchEditText.setTypeface(mTypefaceHeading);
        searchEditText.setTextColor(ContextCompat.getColor(searchEditText.getContext(), ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        searchEditText.setHint("Search ..");
        return true;
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        if (!searchView.isIconified()) {
            searchView.setIconified(true);
        }else{
            finish(); /// Finish Activity
        }
        super.onBackPressed();
    }

    /**
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     * */
    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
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

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        if (searchView != null) {
            if(adapter != null){
                if (!adapter.hasFilter()) {
                    Log.d(TAG, "onPrepareOptionsMenu Clearing SearchView!");
                    searchView.setIconified(true);
                } else {
                    menu.findItem(R.id.action_search).expandActionView();
                    searchView.setQuery(adapter.getFilter(String.class), false);
                    searchView.clearFocus();//Optionally the keyboard can be closed
                }
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }

    /**
     * ATTENTION: This was auto-generated to implement the App Indexing API.
     * See https://g.co/AppIndexing/AndroidStudio for more information.
     */
    public Action getIndexApiAction() {
        return Actions.newView("Shamik", "http://[ENTER-YOUR-URL-HERE]");
    }

    @Override
    public void onStart() {
        super.onStart();

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        FirebaseServiceAdapter.startUserAction(this, getIndexApiAction());
    }

    @Override
    public void onStop() {

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        FirebaseServiceAdapter.endUserAction(this, getIndexApiAction());
        super.onStop();
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        Log.v(TAG, "onQueryTextSubmit called!");
        return onQueryTextChange(query);
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        if (adapter.hasNewFilter(newText)) {
            Log.d(TAG, "onQueryTextChange newText: " + newText);
            adapter.setFilter(newText);
            adapter.filterItems(0L);
            adapter.notifyDataSetChanged();
            setSnackbar(String.valueOf(adapter.getItemCount())
                    + " search results found", "info");
        }
        swipeRefreshLayout.setEnabled(!adapter.hasFilter());
        return false;
    }

    @Override
    public void onUpdateEmptyView(int size) {

    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume RequestsMyListActivity");
        if (broadcastReceiver == null) {
            broadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {

                    // textView.append("\n" +intent.getExtras().get("coordinates"));
                    Log.d(TAG, "onResume broadcastReceiver NOT NULL RequestsMyListActivity");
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

        initializeRecyclerView(swipeRefreshLayout, false, avLoadingIndicatorView);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy RequestsMyListActivity");
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
            Log.d(TAG, "onDestroy broadcastReceiver NOT NULL RequestsMyListActivity");
        }
        USER_IS_ONLINE = 0;
        General.setResetUserOnline(this,"requests_my_activity");
        Log.d(TAG, "RequestsMyListActivity setResetUserOnline");
    }

    private void scheduleNotify() {
        Log.d(TAG, "in scheduleNotify");
        Intent notificationIntent = new Intent(this, GpsService.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, 0, FIVE_MINUTES, pendingIntent);
        }
    }
}
