package in.thinktek.aayaa.ui.activity.list;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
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
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.appindexing.Action;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.appindexing.builders.Actions;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.fragment.select.SelectFragment;

public class SelectActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private SharedPreferences sharedPreferences;
    private TextView textViewActivityTitle,textViewActivitySubTitle,textViewAbbSelectCourseActivity;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private CircleImageView circleImageViewPicSelectCourseActivity;
    private RelativeLayout relativeLayoutOuterImageViewPicSelectCourseActivity,relativeLayoutOuterTextViewAbbSelectCourseActivity,
            relativeLayoutInnerTextViewAbbSelectCourseActivity;

    private boolean hasCircle,hasCircleImage,hasSubtitle;
    private String activityTitle,activitySubtitle,circleImageLink,circleAbb;
    private RelativeLayout relativeLayoutActivityCircleImageMainSelectCourseActivity;
    private LinearLayout linearLayoutActivityTitleMainSelectCourseActivity,linearLayoutMainAppBar;
    private SelectFragment selectFragment;
    private Bundle bundle = new Bundle();
    public static final String TAG = SelectActivity.class.getSimpleName();
    String select = "",type = "";
    int id = 0, extraId = 0;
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
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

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

        setContentView(R.layout.activity_select);
        
        hasCircle = false;
        hasCircleImage = false;
        hasSubtitle = false;
        activitySubtitle = "";
        circleImageLink = "";
        circleAbb = "";
        activityTitle = getIntent().getStringExtra("activity_title");
        select = getIntent().getStringExtra("select");
        type = getIntent().getStringExtra("type");
        id = getIntent().getIntExtra("id",0);
        extraId = getIntent().getIntExtra("extra_id",0);

        Log.d(TAG, "select "+select);
        Log.d(TAG, "type "+type);
        Log.d(TAG, "id "+String.valueOf(id));
        Log.d(TAG, "extraId "+String.valueOf(extraId));

        bundle.putString("select", select);
        bundle.putString("type", type);
        bundle.putInt("id", id);
        bundle.putInt("extra_id", extraId);

        /*Do intent stuff here*/
        
        toolbar = (Toolbar) findViewById(R.id.toolbar_select_activity);
        textViewActivityTitle = (TextView) findViewById(R.id.text_view_title_select_activity);
        textViewActivitySubTitle = (TextView) findViewById(R.id.text_view_sub_title_select_activity);
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.root_layout_select_activity);
        appBarLayout = (AppBarLayout) findViewById(R.id.app_bar_layout_select_activity);
        
        circleImageViewPicSelectCourseActivity = (CircleImageView) findViewById(R.id.circle_image_view_pic_select_activity);

        relativeLayoutOuterImageViewPicSelectCourseActivity = (RelativeLayout) findViewById(R.id.relative_layout_outer_image_view_pic_select_activity);

        relativeLayoutOuterTextViewAbbSelectCourseActivity = (RelativeLayout) findViewById(R.id.relative_layout_outer_text_view_abb_select_activity);

        relativeLayoutInnerTextViewAbbSelectCourseActivity = (RelativeLayout) findViewById(R.id.relative_layout_inner_text_view_abb_select_activity);

        textViewAbbSelectCourseActivity = (TextView) findViewById(R.id.text_view_abb_select_activity);
        textViewAbbSelectCourseActivity.setTypeface(mTypefaceHeading);
        textViewAbbSelectCourseActivity.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        relativeLayoutActivityCircleImageMainSelectCourseActivity = (RelativeLayout) findViewById(R.id.relative_layout_activity_circle_image_main_select_activity);
        linearLayoutActivityTitleMainSelectCourseActivity = (LinearLayout) findViewById(R.id.linear_layout_activity_title_main_select_activity);
        linearLayoutMainAppBar = (LinearLayout) findViewById(R.id.linear_layout_main_app_bar);

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        if(activityTitle.length() > 25){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }else{
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_main_title_text_size));
        }

        if(hasSubtitle) {
            textViewActivitySubTitle.setVisibility(View.VISIBLE);
            textViewActivitySubTitle.setText(activitySubtitle);
            textViewActivitySubTitle.setTypeface(mTypefaceSubHeading);
            textViewActivitySubTitle.setTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
            textViewActivityTitle.setTextSize(R.dimen.list_item_heading_text_size);
            textViewActivityTitle.setVisibility(View.VISIBLE);
        }else{
            textViewActivitySubTitle.setVisibility(View.GONE);
            textViewActivityTitle.setVisibility(View.VISIBLE);
        }

        if(hasCircle){
            if(hasCircleImage){
                relativeLayoutOuterImageViewPicSelectCourseActivity.setVisibility(View.VISIBLE);
                relativeLayoutOuterTextViewAbbSelectCourseActivity.setVisibility(View.GONE);

                String imageLink = circleImageLink;
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSelectCourseActivity);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSelectCourseActivity);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicSelectCourseActivity.getContext()).clear(
                            circleImageViewPicSelectCourseActivity.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicSelectCourseActivity.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicSelectCourseActivity.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicSelectCourseActivity.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterImageViewPicSelectCourseActivity.setVisibility(View.GONE);
                relativeLayoutOuterTextViewAbbSelectCourseActivity.setVisibility(View.VISIBLE);

                textViewAbbSelectCourseActivity.setText(circleAbb);
                textViewAbbSelectCourseActivity.setTypeface(AppConstants.mTypefaceHeading);

                relativeLayoutInnerTextViewAbbSelectCourseActivity.setBackground(ContextCompat.getDrawable(this,
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbSelectCourseActivity.setBackground(ContextCompat.getDrawable(this,
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        }else{
            relativeLayoutActivityCircleImageMainSelectCourseActivity.setVisibility(View.GONE);
        }

        setSupportActionBar(toolbar);
        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));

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

        initializeFragment(savedInstanceState);

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void startIntroAnimation() {

        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewActivityTitle.setTranslationY(-actionbarSize);
        textViewActivitySubTitle.setTranslationY(-actionbarSize);
        relativeLayoutOuterImageViewPicSelectCourseActivity.setTranslationY(-actionbarSize);
        relativeLayoutOuterTextViewAbbSelectCourseActivity.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewActivityTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
        textViewActivitySubTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
        relativeLayoutOuterImageViewPicSelectCourseActivity.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
        relativeLayoutOuterTextViewAbbSelectCourseActivity.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    private void initializeFragment(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            selectFragment = (SelectFragment) getSupportFragmentManager().getFragment(savedInstanceState, STATE_ACTIVE_FRAGMENT);
        }
        if (selectFragment == null) {
            selectFragment = new SelectFragment();
        }
        selectFragment.setArguments(bundle);
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.container_select_activity,
                selectFragment).commit();
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        finish(); /// Finish Activity
        super.onBackPressed();
    }

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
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
        return super.onPrepareOptionsMenu(menu);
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
