package in.thinktek.aayaa.ui.activity;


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
import android.view.MenuInflater;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;

public class ReviewSubjectFavoritesActivity extends AppCompatActivity {
    private static final String TAG = ReviewSubjectFavoritesActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewSettingsTheme;
    private LinearLayout linearLayoutSettings;
    private TextView textViewSettingsThemeTitle;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private FloatingActionButton fabBack;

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

        String activityTitle = "Settings";

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme "+String.valueOf(settingTheme));

        /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        }

        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        setContentView(R.layout.activity_settings);

        toolbar = findViewById(R.id.toolbar_settings_activity);
        textViewActivityTitle = findViewById(R.id.text_view_title_settings_activity);
        coordinatorLayout = findViewById(R.id.root_layout_settings_activity);
        appBarLayout = findViewById(R.id.app_bar_layout_settings_activity);
        fabBack = null;

        linearLayoutSettings = findViewById(R.id.linear_layout_settings_activity);
        cardViewSettingsTheme = findViewById(R.id.card_view_settings_theme);
        textViewSettingsThemeTitle = findViewById(R.id.text_view_settings_title_theme);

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

        if (fabBack != null) {
            fabBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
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

        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_template, menu);
        return true;
    }

    public void onRadioButtonClicked(View view) {
        // Is the button now checked?
        boolean checked = ((RadioButton) view).isChecked();

        // Check which radio button was clicked
        switch(view.getId()) {
            case R.id.radio_button_theme_light: {
                if (checked) {
                    // Pirates are the best
                    setSnackbar("Theme Changed to Light", "info");
                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("settings_theme",0);
                    editor.apply();
                    Log.d(TAG, "onRadioButtonClicked radio_button_theme_light");
                    String settingType = "settings_theme";
                    setSettingsTheme(settingType,0,USER_PRIME_ID,USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
                }
            }
                    break;
            case R.id.radio_button_theme_normal: {
                if (checked) {
                    // Pirates are the best
                    setSnackbar("Theme Changed to Normal", "info");
                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("settings_theme",1);
                    editor.apply();
                    Log.d(TAG, "onRadioButtonClicked radio_button_theme_normal");
                    String settingType = "settings_theme";
                    setSettingsTheme(settingType,1,USER_PRIME_ID,USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
                }
            }
            break;
            case R.id.radio_button_theme_dark: {
                if (checked) {
                    // Pirates are the best
                    setSnackbar("Theme Changed to Dark", "info");
                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("settings_theme",2);
                    editor.apply();
                    Log.d(TAG, "onRadioButtonClicked radio_button_theme_dark");
                    String settingType = "settings_theme";
                    setSettingsTheme(settingType,2,USER_PRIME_ID,USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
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
}

