package in.thinktek.aayaa.ui.activity.start;


import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.appindexing.Action;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.appindexing.builders.Actions;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.fragment.SettingsFragment;

public class SettingsActivity extends AppCompatActivity{

    private static final String TAG = SettingsActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewNotificationsTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewSettingsTheme, cardViewNotifications;
    private LinearLayout linearLayoutSettings;
    private RelativeLayout containerNotificationSettingsActivity;
    private TextView textViewSettingsThemeTitle;
    private AppBarLayout appBarLayout;


    private SettingsFragment settingsFragment;
    private final Bundle bundle = new Bundle();
    private String activityTitle;
    private static final String STATE_ACTIVE_FRAGMENT = "active_fragment";
    int currentTheme = 1;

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

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
        Log.d(TAG, "settingTheme " + settingTheme);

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

        setContentView(R.layout.activity_settings);

        activityTitle = "Settings";

        toolbar = findViewById(R.id.toolbar_settings_activity);
        textViewActivityTitle = findViewById(R.id.text_view_title_settings_activity);
        coordinatorLayout = findViewById(R.id.root_layout_settings_activity);
        appBarLayout = findViewById(R.id.app_bar_layout_settings_activity);

        linearLayoutSettings = findViewById(R.id.linear_layout_settings_activity);
        cardViewSettingsTheme = findViewById(R.id.card_view_settings_theme);
        textViewSettingsThemeTitle = findViewById(R.id.text_view_settings_title_theme);

        cardViewNotifications = findViewById(R.id.card_view_notifications);
        textViewNotificationsTag = findViewById(R.id.text_view_notifications_tag);
        containerNotificationSettingsActivity = findViewById(R.id.container_notification_settings_activity);

        RadioGroup radioGroupTheme = findViewById(R.id.radio_group_theme);
        RadioButton radioButtonLightTheme = findViewById(R.id.radio_button_theme_light);
        RadioButton radioButtonNormalTheme = findViewById(R.id.radio_button_theme_normal);
        RadioButton radioButtonDarkTheme = findViewById(R.id.radio_button_theme_dark);

        textViewSettingsThemeTitle.setText(R.string.settings_title_select_theme);
        textViewSettingsThemeTitle.setTypeface(mTypefaceHeading);
        textViewSettingsThemeTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        radioButtonLightTheme.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        radioButtonNormalTheme.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        radioButtonDarkTheme.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));

        linearLayoutSettings.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorBackground()));
        cardViewSettingsTheme.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewNotifications.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        radioButtonLightTheme.setTypeface(mTypefaceSubHeading);
        radioButtonNormalTheme.setTypeface(mTypefaceSubHeading);
        radioButtonDarkTheme.setTypeface(mTypefaceSubHeading);

        switch(settingTheme){
            case 0:{
                radioButtonLightTheme.setChecked(true);
                radioButtonNormalTheme.setChecked(false);
                radioButtonDarkTheme.setChecked(false);
                radioButtonLightTheme.toggle();
                Log.d(TAG, "radioButtonLightTheme "+radioButtonLightTheme.isChecked());
                Log.d(TAG, "radioButtonNormalTheme "+radioButtonNormalTheme.isChecked());
                Log.d(TAG, "radioButtonDarkTheme "+radioButtonDarkTheme.isChecked());
            }break;

            case 1:{
                radioButtonLightTheme.setChecked(false);
                radioButtonNormalTheme.setChecked(true);
                radioButtonDarkTheme.setChecked(false);
                radioButtonNormalTheme.toggle();
                Log.d(TAG, "radioButtonLightTheme "+radioButtonLightTheme.isChecked());
                Log.d(TAG, "radioButtonNormalTheme "+radioButtonNormalTheme.isChecked());
                Log.d(TAG, "radioButtonDarkTheme "+radioButtonDarkTheme.isChecked());
            }break;

            case 2:{
                radioButtonLightTheme.setChecked(false);
                radioButtonNormalTheme.setChecked(false);
                radioButtonDarkTheme.setChecked(true);
                radioButtonDarkTheme.toggle();
                Log.d(TAG, "radioButtonLightTheme "+radioButtonLightTheme.isChecked());
                Log.d(TAG, "radioButtonNormalTheme "+radioButtonNormalTheme.isChecked());
                Log.d(TAG, "radioButtonDarkTheme "+radioButtonDarkTheme.isChecked());
            }break;
        }

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        textViewNotificationsTag.setText("Notification settings -");
        textViewNotificationsTag.setTypeface(mTypefaceHeading);
        textViewNotificationsTag.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));

        setSupportActionBar(toolbar);

        if(getSupportActionBar() != null){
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

        initializeFragment(savedInstanceState);

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }



    private void initializeFragment(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            settingsFragment = (SettingsFragment) getSupportFragmentManager().getFragment(savedInstanceState, STATE_ACTIVE_FRAGMENT);
        }
        if (settingsFragment == null) {
            settingsFragment = new SettingsFragment();
        }
        settingsFragment.setArguments(bundle);
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.container_notification_settings_activity,
                settingsFragment).commit();
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        finish(); /// Finish Activity
        super.onBackPressed();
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
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     * */
    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
        if (item.getItemId() == android.R.id.home) {// add on result events
            finish(); /// Finish Activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void onRadioButtonClicked(View view) {
        // Is the button now checked?
        boolean checked = ((RadioButton) view).isChecked();

        // Check which radio button was clicked
        switch(view.getId()) {
            case R.id.radio_button_theme_light: {
                if (checked) {
                    setSnackbar("Theme Changed to Light", "info");
                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("settings_theme",0);
                    editor.apply();
                    Log.d(TAG, "onRadioButtonClicked radio_button_theme_light");
                    String settingType = "settings_theme";
                    setSettingsTheme(settingType,0,USER_PRIME_ID,USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);

                    finish();
                    startActivity(getIntent());
                }
            }
                    break;
            case R.id.radio_button_theme_normal: {
                if (checked) {
                    setSnackbar("Theme Changed to Normal", "info");
                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("settings_theme",1);
                    editor.apply();
                    Log.d(TAG, "onRadioButtonClicked radio_button_theme_normal");
                    String settingType = "settings_theme";
                    setSettingsTheme(settingType,1,USER_PRIME_ID,USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);

                    finish();
                    startActivity(getIntent());
                }
            }
            break;
            case R.id.radio_button_theme_dark: {
                if (checked) {
                    setSnackbar("Theme Changed to Dark", "info");
                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("settings_theme",2);
                    editor.apply();
                    Log.d(TAG, "onRadioButtonClicked radio_button_theme_dark");
                    String settingType = "settings_theme";
                    setSettingsTheme(settingType,2,USER_PRIME_ID,USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);

                    finish();
                    startActivity(getIntent());
                }
            }
            break;
        }
    }

    private void setSettingsTheme(String settingType, int value, int userPrimeId, int userAccountId, String userAccountSubType) {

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

    /**
     * ATTENTION: This was auto-generated to implement the App Indexing API.
     * See https://g.co/AppIndexing/AndroidStudio for more information.
     */
    public Action getIndexApiAction() {
        return Actions.newView("ClientShamik", "http://[ENTER-YOUR-URL-HERE]");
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
}

