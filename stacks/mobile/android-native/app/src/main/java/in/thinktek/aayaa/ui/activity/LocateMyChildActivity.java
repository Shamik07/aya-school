package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GUARDIAN_TRACK_CHILD_LOCATION;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.LOCATION_GUARDIAN_TRACK_LOCATION_SETTING;
import static in.thinktek.aayaa.tools.AppConstants.LOCATION_STUDENT_LOCATION;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseLocateMyChildModel;
import in.thinktek.aayaa.model.response.ResponseLocateMyChildObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class LocateMyChildActivity extends AppCompatActivity implements OnMapReadyCallback,
        GoogleMap.OnInfoWindowClickListener {

    private Toolbar toolbar;
    private TextView textViewAppTitle, textViewInSchool;
    private boolean pendingIntroAnimation, inSchool = false;
    CoordinatorLayout coordinatorLayout;
    AppBarLayout appBarLayout;
    Snackbar snackbar;
    FloatingActionButton fabDirection, fabTracking, fabChild;
    private GoogleMap mMap;
    private double locateStudentLatitude = 19.3919,
            locateStudentLongitude = 72.8397;
    private String locateStudentName = "test",locationLastUpdated = "test",
            locateStudentImageLink = "";
    private SharedPreferences sharedPreferences;
    int currentTheme = 1, locationExists = 0;
    private String activityTitle;
    private ProgressDialog progressDialog;

    private SupportMapFragment supportMapFragment;

    public static final String TAG = LocateMyChildActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_ACCOUNT_TYPE.toLowerCase()) {
            case "guardian": {
                setTheme(R.style.GuardianTheme);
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
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                 ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        }

        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        setContentView(R.layout.activity_locate_my_child);

        activityTitle = "Locate my child";

        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        coordinatorLayout = findViewById(R.id.root_layout);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewInSchool = findViewById(R.id.text_view_in_school);
        fabDirection = findViewById(R.id.fab_directions);
        fabTracking = findViewById(R.id.fab_tracking);
        fabChild = findViewById(R.id.fab_child);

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

        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorBackground()));
        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        fabChild.setSize(FloatingActionButton.SIZE_MINI);
        fabChild.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabChild.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentStudent = new Intent(view.getContext(), StudentActivity.class);
                startActivity(intentStudent);
            }
        });

        fabTracking.setSize(FloatingActionButton.SIZE_MINI);
        fabTracking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                changeTrackLocationSetting(view.getContext());
            }
        });

        textViewInSchool.setTextColor(ContextCompat.getColor(
                textViewInSchool.getContext(),R.color.ColorWhite));
        textViewInSchool.setTypeface(AppConstants.mTypefaceHeading);
        textViewInSchool.setBackground(ContextCompat.getDrawable(
                textViewInSchool.getContext(),
                R.drawable.bg_bubble_attendance_present));

        final Context context = this;

        if(GUARDIAN_TRACK_CHILD_LOCATION){
            fabTracking.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    R.color.GuestColorAccent)));
            getStudentLocation(this);
        }else{
            fabTracking.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    R.color.ColorAttendanceAbsent)));
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                    this);
            builder.setTitle("Child tracking feature not enabled");
            builder.setMessage("You have not enabled the child tracking feature." +
                    "\n\nWould you like to enable it right now ?"
            );
            builder.setNegativeButton("NO",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog,
                                            int which) {
                            dialog.dismiss();
                        }
                    });
            builder.setPositiveButton("YES",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog,
                                            int which) {
                            dialog.dismiss();
                            changeTrackLocationSetting(context);
                        }
                    });
            builder.show();
        }

        fabDirection.setSize(FloatingActionButton.SIZE_MINI);
        fabDirection.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDirection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(GUARDIAN_TRACK_CHILD_LOCATION){
                    Uri gmmIntentUri = Uri.parse("google.navigation:q="+String.valueOf(locateStudentLatitude)
                            +","+String.valueOf(locateStudentLongitude)); // "google.navigation:q=28.5675,77.3260"
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                    mapIntent.setPackage("com.google.android.apps.maps");
                    startActivity(mapIntent);
                }else{
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Child tracking feature not enabled");
                    builder.setMessage("You have not enabled the child tracking feature." +
                            "\n\nWould you like to enable it right now ?"
                    );
                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    changeTrackLocationSetting(context);
                                }
                            });
                    builder.show();
                }
            }
        });

        supportMapFragment = (SupportMapFragment)
                getSupportFragmentManager()
                        .findFragmentById(R.id.map);
        supportMapFragment.getMapAsync(this);

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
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
        } else {
            toolbar =  findViewById(R.id.toolbar_white);
            Toolbar toolbarBlack = findViewById(R.id.toolbar_black);
            toolbar.setVisibility(View.VISIBLE);
            toolbarBlack.setVisibility(View.GONE);
            textViewAppTitle = findViewById(R.id.text_view_app_title_white);
        }

        textViewAppTitle.setText(activityTitle);
        if(activityTitle.length() > 15){
            textViewAppTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewAppTitle.setTypeface(mTypefaceHeading);
        textViewAppTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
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

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.setOnInfoWindowClickListener(this);

        setViews(this);
    }

    // Method to set map type based on dialog map type
    private void setMapType(int position) {
        switch (position) {
            case 0:
                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                break;
            case 1:
                mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                mMap.setTrafficEnabled(true);
                break;
            case 2:
                mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                break;
            case 3:
                mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
                break;
        }
    }

    public void setSnackbar(String message, String type) {
        snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                .setAction("Action", null);
        switch (type) {
            case "alert":
                General.ColoredSnackbar.alert(snackbar).show();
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

    @Override
    public void onInfoWindowClick(Marker marker) {

    }

    public void setViews(final Context context) {
        if(GUARDIAN_TRACK_CHILD_LOCATION){
            fabTracking.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    R.color.GuestColorAccent)));

            if(locationExists == 0){
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        context);
                builder.setTitle("Location not found");
                builder.setMessage("We could not find you child's location. This could because of the following reasons -" +
                        "\n\nIf you have just activated this setting then please wait 5 mins for the location to show up"+
                        "\n\nPlease make sure you have installed the app on your child's device"+
                        "\n\nSign in and sign out and then sign in again on your child's device"+
                        "\n\nMake sure you have given location permissions to the app on your child's device"
                );
                builder.setPositiveButton("Okay",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                            }
                        });
                builder.show();
            }else{
                Glide.with(context)
                        .asBitmap()
                        .load(locateStudentImageLink)
                        .apply(new RequestOptions()
                                .dontTransform())
                        .into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                final float scale = context.getResources().getDisplayMetrics().density;
                                int pixels = (int) (25 * scale + 0.5f);
                                Bitmap bitmap = Bitmap.createScaledBitmap(resource, pixels, pixels, true);
                                bitmap = getCroppedBitmap(bitmap,50,50,50);
                                BitmapDescriptor icon = BitmapDescriptorFactory.fromBitmap(bitmap);

                                Marker locationMarker = mMap.addMarker(new MarkerOptions()
                                        .position(new LatLng(locateStudentLatitude, locateStudentLongitude))
                                        .icon(icon)
                                        .snippet(locationLastUpdated)
                                        .title(locateStudentName));

                                locationMarker.showInfoWindow();
                                bitmap.recycle();
                            }
                        });

                CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                        new LatLng(locateStudentLatitude, locateStudentLongitude),
                        Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
                mMap.animateCamera(cameraUpdate);
            }
        }else{
            fabTracking.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    R.color.ColorAttendanceAbsent)));
        }

        if(inSchool){
            textViewInSchool.setText("In school");
            textViewInSchool.setBackground(ContextCompat.getDrawable(
                    textViewInSchool.getContext(),
                    R.drawable.bg_bubble_attendance_present));
        }else{
            textViewInSchool.setText("Outside school");
            textViewInSchool.setBackground(ContextCompat.getDrawable(
                    textViewInSchool.getContext(),
                    R.drawable.bg_bubble_attendance_absent));
        }
    }

    private Bitmap getCroppedBitmap(Bitmap bitmap, Integer cx, Integer cy, Integer radius) {
        int diam = radius << 1;
        Bitmap targetBitmap = Bitmap.createBitmap(diam, diam, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(targetBitmap);
        final int color = 0xff424242;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawCircle(radius, radius, radius, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, -cx+radius, -cy+radius, paint);
        return targetBitmap;
    }

    private void changeTrackLocationSetting(final Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Changing ....");
        progressDialog.setTitle("Switch child tracking");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        if (isOnline()) {
            String url = URL_API + LOCATION_GUARDIAN_TRACK_LOCATION_SETTING;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d(TAG, "Response LOCATION_GUARDIAN_TRACK_LOCATION_SETTING " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error,result;
                        ResponseObjectModel responseObjectModel;

                        if (response != null && !response.isEmpty()) {
                            responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            if (error) {
                                setSnackbar("Unable to change child tracking setting. Please try again", "info");
                                progressDialog.dismiss();
                            } else {
                                result = responseObjectModel.getResponse();
                                if (result) {
                                    if(GUARDIAN_TRACK_CHILD_LOCATION){
                                        GUARDIAN_TRACK_CHILD_LOCATION = false;
                                        mMap.clear();
                                    }else{
                                        GUARDIAN_TRACK_CHILD_LOCATION = true;
                                        getStudentLocation(context);
                                    }

                                    setViews(context);
                                    progressDialog.dismiss();
                                } else {
                                    setSnackbar("Unable to change child tracking setting. Please try again", "info");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to change child tracking setting. Please try again", "info");
                            progressDialog.dismiss();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to change child tracking setting. Please try again", "info");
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

                        Log.d(TAG, "Response LOCATION_GUARDIAN_TRACK_LOCATION_SETTING " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error,result;
                        ResponseObjectModel responseObjectModel;

                        if (response != null && !response.isEmpty()) {
                            responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            if (error) {
                                setSnackbar("Unable to change child tracking setting. Please try again", "info");
                                progressDialog.dismiss();
                            } else {
                                result = responseObjectModel.getResponse();
                                if (result) {
                                    if(GUARDIAN_TRACK_CHILD_LOCATION){
                                        GUARDIAN_TRACK_CHILD_LOCATION = false;
                                        mMap.clear();
                                    }else{
                                        GUARDIAN_TRACK_CHILD_LOCATION = true;
                                        getStudentLocation(context);
                                    }

                                    setViews(context);
                                    progressDialog.dismiss();
                                } else {
                                    setSnackbar("Unable to change child tracking setting. Please try again", "info");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to change child tracking setting. Please try again", "info");
                            progressDialog.dismiss();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to change child tracking setting. Please try again", "info");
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
        }else{
            setSnackbar("Unable to connect to the internet. Please try again", "info");
            progressDialog.dismiss();
        }
    }

    private void getStudentLocation(final Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Getting location ....");
        progressDialog.setTitle("Fetching your child's location");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        if (isOnline()) {
            String url = URL_API + LOCATION_STUDENT_LOCATION;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response LOCATION_STUDENT_LOCATION " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        ResponseLocateMyChildObjectModel responseLocateMyChildObjectModel;
                        ResponseLocateMyChildModel responseLocateMyChildModel;

                        if (response != null && !response.isEmpty()) {
                            responseLocateMyChildObjectModel = mGson.fromJson(response, ResponseLocateMyChildObjectModel.class);
                            error = responseLocateMyChildObjectModel.isError();
                            if (error) {
                                setSnackbar("Unable to get your child's location. Please try again", "info");
                                progressDialog.dismiss();
                            } else {
                                responseLocateMyChildModel = responseLocateMyChildObjectModel.getResponseLocateMyChildModel();

                                locationExists = responseLocateMyChildModel.getLocationExists();
                                locationLastUpdated = responseLocateMyChildModel.getLastUpdated();
                                locateStudentName = responseLocateMyChildModel.getStudentName();
                                locateStudentImageLink = responseLocateMyChildModel.getImageLink();
                                inSchool = responseLocateMyChildModel.isInSchool();
                                locateStudentLatitude = responseLocateMyChildModel.getStudentLat();
                                locateStudentLongitude = responseLocateMyChildModel.getStudentLan();

                                setViews(context);
                                progressDialog.dismiss();
                            }
                        } else {
                            setSnackbar("Unable to get your child's location. Please try again", "info");
                            progressDialog.dismiss();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get your child's location. Please try again", "info");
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
                        Log.d(TAG, "Response LOCATION_STUDENT_LOCATION " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        ResponseLocateMyChildObjectModel responseLocateMyChildObjectModel;
                        ResponseLocateMyChildModel responseLocateMyChildModel;

                        if (response != null && !response.isEmpty()) {
                            responseLocateMyChildObjectModel = mGson.fromJson(response, ResponseLocateMyChildObjectModel.class);
                            error = responseLocateMyChildObjectModel.isError();
                            if (error) {
                                setSnackbar("Unable to get your child's location. Please try again", "info");
                                progressDialog.dismiss();
                            } else {
                                responseLocateMyChildModel = responseLocateMyChildObjectModel.getResponseLocateMyChildModel();

                                locationExists = responseLocateMyChildModel.getLocationExists();
                                locationLastUpdated = responseLocateMyChildModel.getLastUpdated();
                                locateStudentName = responseLocateMyChildModel.getStudentName();
                                locateStudentImageLink = responseLocateMyChildModel.getImageLink();
                                inSchool = responseLocateMyChildModel.isInSchool();
                                locateStudentLatitude = responseLocateMyChildModel.getStudentLat();
                                locateStudentLongitude = responseLocateMyChildModel.getStudentLan();

                                setViews(context);
                                progressDialog.dismiss();
                            }
                        } else {
                            setSnackbar("Unable to get your child's location. Please try again", "info");
                            progressDialog.dismiss();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get your child's location. Please try again", "info");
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
        }else{
            setSnackbar("Unable to connect to the internet. Please try again", "info");
            progressDialog.dismiss();
        }
    }
}
