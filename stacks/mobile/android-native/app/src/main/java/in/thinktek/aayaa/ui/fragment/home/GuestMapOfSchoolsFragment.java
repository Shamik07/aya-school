package in.thinktek.aayaa.ui.fragment.home;


import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static android.app.Activity.RESULT_OK;
import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_ID;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_NAME;
import static in.thinktek.aayaa.tools.AppConstants.HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.MAP_OF_SCHOOLS_DATABASE_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.MY_CURRENT_LOCATION;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_LIST_OF_SCHOOLS;
import static in.thinktek.aayaa.tools.AppConstants.STREAM_ID;
import static in.thinktek.aayaa.tools.AppConstants.STREAM_NAME;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.afollestad.materialdialogs.MaterialDialog;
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
import com.github.clans.fab.FloatingActionMenu;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lsjwzh.widget.materialloadingprogressbar.CircleProgressBar;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.guest.GuestMapOfSchoolsModel;
import in.thinktek.aayaa.model.lists.guest.GuestMapOfSchoolsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.CustomInfoWindowGoogleMap;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewJobPostingActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.single.FilterActivity;
import in.thinktek.aayaa.ui.activity.viewpager.ApplicationsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;
import in.thinktek.aayaa.ui.fragment.FragmentDialogError;
import timber.log.Timber;

/**
 * A simple {@link Fragment} subclass.
 */
public class GuestMapOfSchoolsFragment extends Fragment implements OnMapReadyCallback, View.OnClickListener, LocationListener,
        GoogleMap.OnInfoWindowClickListener, ResultCallback<LocationSettingsResult>, GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {

    private static String key = "jsonListOfSchools" + "_" + USER_ID + "_" + USER_SUB_ACCOUNT_TYPE + "_" + SCHOOL_LIST_OF_SCHOOLS;
    private static String url = URL_API + SCHOOL_LIST_OF_SCHOOLS;
    boolean streamSelected = false, courseSelected = false;
    private int updateFrequency = 300000; // 5 mins
    private int firstRun = 0;

    private com.github.clans.fab.FloatingActionButton mFabLayer, mFabLocation, fabFilter;
    int showController = 0;
    com.github.clans.fab.FloatingActionButton mFabShowSchools, mFabShowVacancies;
    private GoogleMap mMap;
    private MaterialDialog progressDialog;
    public static final String TAG = GuestMapOfSchoolsFragment.class.getSimpleName();

    FloatingActionMenu fabMenu;
    com.github.clans.fab.FloatingActionButton fabShowAll, fabFilterByStream, fabFilterByCourse, fabShowMySubjectsVacancies;

    private boolean mIsAppFirstLaunched = true;

    // Provides the entry point to Google Play services
    protected GoogleApiClient mGoogleApiClient;

    // The desired interval for location updates. Inexact. Updates may be more or less frequent
    private static final long UPDATE_INTERVAL_IN_MILLISECONDS = 10000;

    // The fastest rate for active location updates. Exact. Updates will never be more frequent
    // than this value.
    private static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS =
            UPDATE_INTERVAL_IN_MILLISECONDS / 2;

    // Stores parameters for requests to the FusedLocationProviderApi
    protected LocationRequest mLocationRequest;

    // Constant used in the location settings dialog
    protected static final int REQUEST_CHECK_SETTINGS = 0x1;
    protected static final int REQUEST_FILTER_STREAM = 101;
    protected static final int REQUEST_FILTER_COURSE = 102;

    // Stores the types of location services the client is interested in using. Used for checking
    // settings to determine if the device has optimal location settings.
    protected LocationSettingsRequest mLocationSettingsRequest;

    // Tracks the status of the location updates request. Value changes when the user presses the
    // Start Updates and Stop Updates buttons.
    protected Boolean mRequestingLocationUpdates = false;

    // Create hashmap variable to store marker id and location id
    private HashMap<String, String> mLocationIdsOnMarkers = new HashMap<>();

    // Create string variable to store category id
    //private String mSelectedCategoryId = "0";

    // Create objects and variables for map configuration
    float[] mCheckDistances = new float[1];
    private int mSelectedMapType;
    public static double mCurrentLatitude, mCurrentLongitude;
    private int mLocationResultStatus = -1;

    private static final int REQUEST_ACCESS_FINE_LOCATION = 0;

    // Flag permission
    private boolean mFlagGranted = true;

    private CircleProgressBar circleProgressBar;

    private Context context = MyApplication.getAppContext();
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private boolean isFilterActive = false;

    private View view;
    SharedPreferences sharedPreferences;
    int settingTheme = 0;
    private ImageView imageViewCurrentFilter;

    private static GuestMapOfSchoolsObjectModel guestMapOfSchoolsObjectModel;
    private List<GuestMapOfSchoolsModel> listGuestMapOfSchoolsModel;
    View coordinatorLayout;
    public Snackbar snackbar;

    public int listSize = 0;

    FusedLocationProviderClient mFusedLocationClient;

    public GuestMapOfSchoolsFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        if (view != null) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null) {
                parent.removeView(view);
            }
        }
        try {
            view = inflater.inflate(R.layout.fragment_guest_map_of_schools, container, false);
            // Inflate the layout for this fragment
        } catch (InflateException e) {
            /* Map Already there */
            Timber.d(TAG, "catch error");
        }

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());

        sharedPreferences = getActivity().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        settingTheme = sharedPreferences.getInt("settings_theme", 1);
        key = "jsonMapOfSchools" + "_" + USER_ID + "_" + USER_SUB_ACCOUNT_TYPE + "_" + SCHOOL_LIST_OF_SCHOOLS;

        // Connect view objects with view ids in xml
        coordinatorLayout = getActivity().findViewById(android.R.id.content);
        circleProgressBar = view.findViewById(R.id.progress_loading);
        circleProgressBar.setVisibility(GONE);
        mFabLayer = view.findViewById(R.id.fab_layer);
        mFabLocation = view.findViewById(R.id.fab_location);

        mFabShowSchools = view.findViewById(R.id.fab_show_schools);
        mFabShowSchools.setClickable(true);
        mFabShowVacancies = view.findViewById(R.id.fab_show_vacancies);
        mFabShowVacancies.setClickable(true);
        SupportMapFragment mMapFragment = (SupportMapFragment) this.getChildFragmentManager()
                .findFragmentById(R.id.map);

        imageViewCurrentFilter = view.findViewById(R.id.image_view_current_filter);

        fabMenu = view.findViewById(R.id.fab_menu);
        fabFilter = view.findViewById(R.id.fab_filter);
        fabFilter.show(true);
        fabMenu.setVisibility(View.GONE);

        fabShowAll = view.findViewById(R.id.fab_button_1);
        fabShowAll.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabShowAll.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabShowAll.setImageResource(R.drawable.ic_all_out_white_24dp);
        fabShowAll.setLabelText("Show all");
        fabShowAll.setOnClickListener(this);

        fabFilterByStream = view.findViewById(R.id.fab_button_2);
        fabFilterByStream.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByStream.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByStream.setImageResource(R.drawable.ic_grid_on_white_24dp);
        fabFilterByStream.setLabelText("Filter by stream");
        fabFilterByStream.setOnClickListener(this);

        fabFilterByCourse = view.findViewById(R.id.fab_button_3);
        fabFilterByCourse.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByCourse.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByCourse.setImageResource(R.drawable.ic_gradient_white_24dp);
        fabFilterByCourse.setLabelText("Filter by course");
        fabFilterByCourse.setOnClickListener(this);

        fabShowMySubjectsVacancies = view.findViewById(R.id.fab_button_4);
        fabShowMySubjectsVacancies.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabShowMySubjectsVacancies.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabShowMySubjectsVacancies.setImageResource(R.drawable.ic_format_list_numbered_white_24dp);
        fabShowMySubjectsVacancies.setLabelText("Show my subjects vacancies");
        fabShowMySubjectsVacancies.setOnClickListener(this);

        // Set default map type
        mSelectedMapType = Utils.ARG_DEFAULT_MAP_TYPE;

        // Set up map
        mMapFragment.getMapAsync(this);

        // Hide fab button first
        hideFab();

        fabFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isFilterActive = true;
                fabFilter.hide(true);
                fabMenu.open(true);
                fabMenu.setVisibility(View.VISIBLE);
                fabMenu.performClick();
            }
        });

        fabMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isFilterActive) {
                    fabFilter.hide(true);
                    fabMenu.setVisibility(View.VISIBLE);
                    isFilterActive = false;
                } else {
                    fabFilter.show(true);
                    fabMenu.setVisibility(View.GONE);
                }
            }
        });

        // Set listener to fab buttons
        mFabLayer.setOnClickListener(this);
        mFabLocation.setOnClickListener(this);

        mFabLayer.setImageResource(R.drawable.ic_layers_white_24dp);
        mFabLocation.setImageResource(R.drawable.ic_my_location_white_24dp);
        fabFilter.setImageResource(R.drawable.ic_filter_white_24dp);

        mFabShowSchools.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showController = 0;
                setShowController();
                Timber.d(TAG, "fab_show_schools showController " + String.valueOf(showController));
                switch (MAP_OF_SCHOOLS_DATABASE_TYPE) {
                    case "map_all_nearest": {
                        setSnackbar(coordinatorLayout, "Showing all schools and institutes on map", "info");
                        if (listSize == 0) {
                            checkLocation();
                        }
                    }
                    break;

                    case "map_stream_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + STREAM_NAME + " schools and institutes on map", "info");
                        if (listSize == 0) {
                            checkLocation();
                        }
                    }
                    break;

                    case "map_course_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + COURSE_NAME + " schools and institutes on map", "info");
                        if (listSize == 0) {
                            checkLocation();
                        }
                    }
                    break;

                    case "vacancy_map_all_nearest": {
                        setSnackbar(coordinatorLayout, "Showing all schools and institutes on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "map_all_nearest";
                        checkDatabase(false);
                    }
                    break;

                    case "vacancy_map_stream_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + STREAM_NAME + " schools and institutes on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "map_stream_nearest";
                        checkDatabase(false);
                    }
                    break;

                    case "vacancy_map_course_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + COURSE_NAME + " schools and institutes on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "map_course_nearest";
                        checkDatabase(false);
                    }
                    break;

                    case "vacancy_map_my_subjects_nearest": {
                        setSnackbar(coordinatorLayout, "Showing all schools and institutes on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "map_all_nearest";
                        checkDatabase(false);
                    }
                    break;
                }
            }
        });

        mFabShowVacancies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showController = 1;
                setShowController();
                Timber.d(TAG, "fab_show_schools showController " + String.valueOf(showController));
                switch (MAP_OF_SCHOOLS_DATABASE_TYPE) {
                    case "map_all_nearest": {
                        setSnackbar(coordinatorLayout, "Showing all vacancies on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_all_nearest";
                        checkDatabase(false);
                    }
                    break;

                    case "map_stream_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + STREAM_NAME + " related vacancies on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_stream_nearest";
                        checkDatabase(false);
                    }
                    break;

                    case "map_course_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + COURSE_NAME + " related vacancies on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_course_nearest";
                        checkDatabase(false);
                    }
                    break;

                    case "vacancy_map_all_nearest": {
                        setSnackbar(coordinatorLayout, "Showing all related vacancies on map", "info");
                    }
                    break;

                    case "vacancy_map_stream_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + STREAM_NAME + " related vacancies on map", "info");
                    }
                    break;

                    case "vacancy_map_course_nearest": {
                        setSnackbar(coordinatorLayout, "Showing " + COURSE_NAME + " related vacancies on map", "info");
                    }
                    break;

                    case "vacancy_map_my_subjects_nearest": {
                        setSnackbar(coordinatorLayout, "Showing vacancies related to your subjects on map", "info");
                        MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_my_subjects_nearest";
                        checkDatabase(false);
                    }
                    break;
                }
            }
        });

        checkForPreviousVariables();
        // Set progress circle loading color
        circleProgressBar.setColorSchemeResources(R.color.GuestColorAccent);
        setShowController();
        Timber.d(TAG, "in onCreateView");
        context = view.getContext();
        return view;
    }

    private void checkForPreviousVariables() {
        switch (MAP_OF_SCHOOLS_DATABASE_TYPE) {
            case "map_all_nearest": {
                MAP_OF_SCHOOLS_DATABASE_TYPE = "map_all_nearest";
                showController = 0;
            }
            break;

            case "stream_nearest": {
                if (showController > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_stream_nearest";
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "map_stream_nearest";
                }
            }
            break;

            case "all_nearest": {
                if (showController > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_all_nearest";
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "map_all_nearest";
                }
            }
            break;

            case "course_nearest": {
                if (showController > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_course_nearest";
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "map_course_nearest";
                }
            }
            break;

            case "map_stream_nearest": {
                showController = 0;
            }
            break;

            case "map_course_nearest": {
                showController = 0;
            }
            break;

            case "vacancy_map_all_nearest": {
                showController = 1;
            }
            break;

            case "vacancy_map_stream_nearest": {
                showController = 1;
            }
            break;

            case "vacancy_map_course_nearest": {
                showController = 1;
            }
            break;

            case "vacancy_map_my_subjects_nearest": {
                showController = 1;
            }
            break;
        }
    }

    private void setShowController() {
        if (showController > 0) {
            mFabShowVacancies.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            mFabShowVacancies.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            mFabShowVacancies.setImageResource(R.drawable.ic_markunread_mailbox_white_24dp);

            mFabShowSchools.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            mFabShowSchools.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            mFabShowSchools.setImageResource(R.drawable.ic_school_white_24dp);

            fabShowMySubjectsVacancies.setVisibility(View.VISIBLE);
        } else {
            mFabShowVacancies.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            mFabShowVacancies.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            mFabShowVacancies.setImageResource(R.drawable.ic_markunread_mailbox_white_24dp);

            mFabShowSchools.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            mFabShowSchools.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            mFabShowSchools.setImageResource(R.drawable.ic_school_white_24dp);

            fabShowMySubjectsVacancies.setVisibility(View.GONE);
        }
    }

    private void checkLocation() {
        buildGoogleApiClient();
        checkDatabase(true);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = getActivity();
        // Build Google API client. Check if Google play services is available and get user position.
        checkLocation();
    }

    private void hideFab() {
        ViewCompat.animate(mFabLayer).scaleX(0f).scaleY(0f).alpha(0f).setDuration(100).start();
        ViewCompat.animate(mFabLocation).scaleX(0f).scaleY(0f).alpha(0f).setDuration(100).start();
        ViewCompat.animate(fabMenu).scaleX(0f).scaleY(0f).alpha(0f).setDuration(100).start();
        ViewCompat.animate(mFabShowSchools).scaleX(0f).scaleY(0f).alpha(0f).setDuration(100).start();
        ViewCompat.animate(mFabShowVacancies).scaleX(0f).scaleY(0f).alpha(0f).setDuration(100).start();
    }

    private void showFab() {
        ViewCompat.animate(mFabLayer).scaleX(1f).scaleY(1f).alpha(1f).setDuration(100).setStartDelay(300L).start();
        ViewCompat.animate(mFabLocation).scaleX(1f).scaleY(1f).alpha(1f).setDuration(100).setStartDelay(300L).start();
        ViewCompat.animate(fabMenu).scaleX(1f).scaleY(1f).alpha(1f).setDuration(100).setStartDelay(300L).start();
        ViewCompat.animate(mFabShowSchools).scaleX(1f).scaleY(1f).alpha(1f).setDuration(100).setStartDelay(300L).start();
        ViewCompat.animate(mFabShowVacancies).scaleX(1f).scaleY(1f).alpha(1f).setDuration(100).setStartDelay(300L).start();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        if (mIsAppFirstLaunched) {
            progressDialog = new MaterialDialog.Builder(getActivity())
                    .content(R.string.getting_user_position)
                    .progress(true, 0)
                    .progressIndeterminateStyle(false)
                    .cancelable(false)
                    .show();
        }

        mMap = googleMap;
        mMap.setOnInfoWindowClickListener(this);
        setMapType(mSelectedMapType);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setMapToolbarEnabled(false);

        if (ContextCompat.checkSelfPermission(getActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    Activity#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for Activity#requestPermissions for more details.
            return;
        }
        mMap.setMyLocationEnabled(true);

        Timber.d(TAG, "onMapReady");
        try {
            switch (settingTheme) {
                case 0: {
                    Timber.d(TAG, "map is day");
                    // We don't know what mode we're in, assume notnight
                    boolean success = mMap.setMapStyle(
                            MapStyleOptions.loadRawResourceStyle(
                                    getActivity(), R.raw.style_normal_json));
                    if (!success) {
                        Timber.d(TAG,  "Style parsing failed.");
                    }
                }
                break;

                case 1: {
                    Timber.d(TAG, "map is normal");
                    // Night mode is not active, we're in day time
                    boolean success = mMap.setMapStyle(
                            MapStyleOptions.loadRawResourceStyle(
                                    getActivity(), R.raw.style_day_json));
                    if (!success) {
                        Timber.d(TAG, "Style parsing failed.");
                    }
                }
                break;

                case 2: {
                    Timber.d(TAG, "map is night");
                    // Night mode is active, we're at night!
                    boolean success = mMap.setMapStyle(
                            MapStyleOptions.loadRawResourceStyle(
                                    getActivity(), R.raw.style_night_json));
                    if (!success) {
                        Log.e("MapsActivityRaw", "Style parsing failed.");
                    }
                }
                break;

                default: {
                    boolean success = mMap.setMapStyle(null);
                    if (!success) {
                        Timber.d(TAG, "Style parsing failed.");
                    }
                }
                break;
            }
            checkDatabase(false);
        } catch (Resources.NotFoundException e) {
            Timber.d(TAG, "Can't find style.", e);
        }

    }

    //Builds a GoogleApiClient. Uses the {@code #addApi} method to request the
    protected synchronized void buildGoogleApiClient() {
        if (mGoogleApiClient == null && checkGooglePlayService()) {
            Timber.d(TAG, "Building GoogleApiClient");
            mGoogleApiClient = new GoogleApiClient.Builder(getActivity())
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .addApi(LocationServices.API)
                    .build();
            mLocationRequest = new LocationRequest();

            // Sets the desired interval for active location updates. This interval is
            // inexact. You may not receive updates at all if no location sources are available, or
            // you may receive them slower than requested. You may also receive updates faster than
            // requested if other applications are requesting location at a faster interval.
            mLocationRequest.setInterval(UPDATE_INTERVAL_IN_MILLISECONDS);

            // Sets the fastest rate for active location updates. This interval is exact, and your
            // application will never receive updates faster than this value.
            mLocationRequest.setFastestInterval(FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS);

            mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

            LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
            builder.addLocationRequest(mLocationRequest);
            builder.setAlwaysShow(true);
            mLocationSettingsRequest = builder.build();

            PendingResult<LocationSettingsResult> result =
                    LocationServices.SettingsApi.checkLocationSettings(
                            mGoogleApiClient,
                            mLocationSettingsRequest
                    );
            result.setResultCallback(this);

        } else {
            // Display an error dialog
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(0, getActivity(), 0);
            if (dialog != null) {
                FragmentDialogError errorFragment = new FragmentDialogError();
                errorFragment.setDialog(dialog);
                FragmentTransaction ft = this.getChildFragmentManager().beginTransaction();
                ft.add(errorFragment, null);
                ft.commitAllowingStateLoss();
            }
        }
    }

    //**** Start: Setting Location ****//
    // Check google play service if available run map
    private boolean checkGooglePlayService() {
        /*
          verify that Google Play services is available before making a request.
          @return true if Google Play services is available, otherwise false
         */
        int resultCode = GooglePlayServicesUtil.isGooglePlayServicesAvailable(getActivity());

        // If Google Play services is available
        if (ConnectionResult.SUCCESS == resultCode) {
            // In debug mode, log the status
            // Timber.d(TAG, getString(R.string.play_services_available));
            return true;
            // Google Play services was not available for some reason
        } else {
            // Display an error dialog
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(resultCode, getActivity(), 0);
            if (dialog != null) {
                FragmentDialogError errorFragment = new FragmentDialogError();
                errorFragment.setDialog(dialog);
                FragmentTransaction ft = this.getChildFragmentManager().beginTransaction();
                ft.add(errorFragment, null);
                ft.commitAllowingStateLoss();
            }
            return false;
        }
    }

    /**
     * The callback invoked when
     * {@link com.google.android.gms.location.SettingsApi#checkLocationSettings(GoogleApiClient,
     * LocationSettingsRequest)} is called. Examines the
     * {@link LocationSettingsResult} object and determines if
     * location settings are adequate. If they are not, begins the process of presenting a location
     * settings dialog to the user.
     */
    @Override
    public void onResult(LocationSettingsResult locationSettingsResult) {

        final Status status = locationSettingsResult.getStatus();
        switch (status.getStatusCode()) {
            case LocationSettingsStatusCodes.SUCCESS:
                Timber.d(TAG, "All location settings are satisfied.");
                if (MY_CURRENT_LOCATION == null) {
                    Timber.d(TAG, "onResult SUCCESS MY_CURRENT_LOCATION == null");
                    if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED
                            && ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) {
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                        return;
                    }

                    mFusedLocationClient.getLastLocation()
                            .addOnSuccessListener(getActivity(), new OnSuccessListener<Location>() {
                                @Override
                                public void onSuccess(Location location) {
                                    // Got last known location. In some rare situations, this can be null.
                                    if (location != null) {
                                        // Logic to handle location object
                                        MY_CURRENT_LOCATION = location;
                                        Timber.d(TAG, "Reached new location code");
                                        USER_LAT = MY_CURRENT_LOCATION.getLatitude();
                                        USER_LON = MY_CURRENT_LOCATION.getLongitude();
                                    }
                                }
                            });

                    //MY_CURRENT_LOCATION = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient);
                    //USER_LAT = MY_CURRENT_LOCATION.getLatitude();
                    //USER_LON = MY_CURRENT_LOCATION.getLongitude();
                }
                startLocationUpdates();
                break;

            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                Timber.d(TAG,
                        "Location settings are not satisfied. Show the user a dialog to" +
                                "upgrade location settings ");

                try {
                    // Show the dialog by calling startResolutionForResult(), and check the result
                    // in onActivityResult().
                    status.startResolutionForResult(getActivity(), REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException e) {
                    Timber.d(TAG, "PendingIntent unable to execute request.");
                }
                break;

            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                Timber.d(TAG,
                        "Location settings are inadequate, and cannot be fixed here. Dialog " +
                                "not created.");
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Timber.d(TAG, "onActivityResult");
        if (resultCode == RESULT_OK) {
            mLocationResultStatus = resultCode;
            switch (requestCode) {
                // Check for the integer request code originally supplied to startResolutionForResult().
                // If OK selected, then update user location, else if no button selected use default
                // location.
                case REQUEST_CHECK_SETTINGS:
                    switch (resultCode) {
                        case RESULT_OK:
                            // If GPS enabled, start location update to get user position
                            Timber.d(TAG,
                                    "User agreed to make required location settings changes.");
                            startLocationUpdates();
                            break;
                        case Activity.RESULT_CANCELED:
                            // If GPS not enabled, set default user position
                            MY_CURRENT_LOCATION = new Location("");
                            MY_CURRENT_LOCATION.setLatitude(Utils.ARG_DEFAULT_LATITUDE);
                            MY_CURRENT_LOCATION.setLongitude(Utils.ARG_DEFAULT_LONGITUDE);
                            mCurrentLatitude = Utils.ARG_DEFAULT_LATITUDE;
                            mCurrentLongitude = Utils.ARG_DEFAULT_LONGITUDE;

                            USER_LAT = MY_CURRENT_LOCATION.getLatitude();
                            USER_LON = MY_CURRENT_LOCATION.getLongitude();

                            getUserPosition(mCurrentLatitude, mCurrentLongitude);
                            //new SyncGetLocations().execute();
                            showFab();
                            break;
                    }
                    break;

                case REQUEST_FILTER_STREAM: {
                    streamSelected = true;
                    STREAM_ID = data.getIntExtra("select_id", 0);
                    STREAM_NAME = data.getStringExtra("select_title");
                    if (showController > 0) {
                        setSnackbar(coordinatorLayout, "Showing " + STREAM_NAME + " stream related vacancies on map", "info");
                    } else {
                        setSnackbar(coordinatorLayout, "Showing " + STREAM_NAME + " stream related schools and institutes on map", "info");
                    }
                    checkDatabase(false);
                }
                break;

                case REQUEST_FILTER_COURSE: {
                    courseSelected = true;
                    COURSE_ID = data.getIntExtra("select_id", 0);
                    COURSE_NAME = data.getStringExtra("select_title");
                    if (showController > 0) {
                        setSnackbar(coordinatorLayout, "Showing " + COURSE_NAME + " course related vacancies on map", "info");
                    } else {
                        setSnackbar(coordinatorLayout, "Showing " + COURSE_NAME + " course related schools and institutes on map", "info");
                    }
                    checkDatabase(false);
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_FILTER_STREAM) {
                streamSelected = false;
                setSnackbar(coordinatorLayout, "Failed to select stream", "alert");
            } else if (requestCode == REQUEST_FILTER_COURSE) {
                courseSelected = false;
                setSnackbar(coordinatorLayout, "Failed to select course", "alert");
            }
        }
    }

    @Override
    public void onConnectionSuspended(int cause) {
        Timber.d(TAG, "Connection suspended");
    }

    /*
     * called by Location Services if the attempt to
     * Location Services fails.
     */
    @Override
    public void onConnectionFailed(ConnectionResult connectionResult) {
        Timber.d(TAG, "onConnectionFailed");
        /*
         * Google Play services can resolve some errors it detects.
         * If the error has a resolution, try sending an Intent to
         * start a Google Play services activity that can resolve
         * error.
         */
        if (connectionResult.hasResolution()) {
            try {

                // Start an Activity that tries to resolve the error
                connectionResult.startResolutionForResult(
                        getActivity(),
                        9000);

                /*
                 * thrown if Google Play services canceled the original
                 * PendingIntent
                 */

            } catch (IntentSender.SendIntentException e) {

                // Log the error
                e.printStackTrace();
                Log.i("onConnectionFailed", "" + e);
            }
        } else {
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(0, getActivity(), 0);
            if (dialog != null) {
                FragmentDialogError errorFragment = new FragmentDialogError();
                errorFragment.setDialog(dialog);
                FragmentTransaction ft = this.getChildFragmentManager().beginTransaction();
                ft.add(errorFragment, null);
                ft.commitAllowingStateLoss();
            }
        }
    }

    /**
     * Requests location updates from the FusedLocationApi.
     */
    protected void startLocationUpdates() {
        // When request permission mFlagGranted false
        mFlagGranted = false;
        if (!mayRequestLocations()) {
            return;
        }

        // It can prosses after get permission(Marshmallow)
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }

        if (mMap != null) {
            mMap.setMyLocationEnabled(true);
        }
        // after get permission mFlagGranted true
        mFlagGranted = true;

        LocationServices.FusedLocationApi.requestLocationUpdates(
                mGoogleApiClient,
                mLocationRequest,
                this
        ).setResultCallback(new ResultCallback<Status>() {
            @Override
            public void onResult(Status status) {
                mRequestingLocationUpdates = true;
            }
        });
        Timber.d(TAG, "startLocationUpdates");
    }

    // Implement permissions requests on apps that target API level 23 or higher, and are
    // running on a device that's running Android 6.0 (API level 23) or higher.
    // If the device or the app's targetSdkVersion is 22 or lower, the system prompts the user
    // to grant all dangerous permissions when they install or update the app.
    private boolean mayRequestLocations() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            return true;
        }

        // If already choose deny once
        if (shouldShowRequestPermissionRationale(ACCESS_FINE_LOCATION)) {
            askPermissionDialog();
        } else {
            requestPermissions(new String[]{ACCESS_FINE_LOCATION}, REQUEST_ACCESS_FINE_LOCATION);
        }
        return false;
    }

    /**
     * Callback received when a permissions request has been completed.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_ACCESS_FINE_LOCATION) {
            if (grantResults.length == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // permission was granted, yay! Do the
                // location-related task you need to do.
                startLocationUpdates();
                Timber.d(TAG, "Request Location Allowed");
            } else {
                // permission was not granted
                if (getContext() == null) {
                    return;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (shouldShowRequestPermissionRationale(ACCESS_FINE_LOCATION)) {
                        startLocationUpdates();
                    } else {
                        permissionSettingDialog();
                    }
                }
            }
        }
    }

    /**
     * Removes location updates from the FusedLocationApi.
     */
    protected void stopLocationUpdates() {
        // It is a good practice to remove location requests when the activity is in a paused or
        // stopped state. Doing so helps battery performance and is especially
        // recommended in applications that request frequent location updates.
        LocationServices.FusedLocationApi.removeLocationUpdates(
                mGoogleApiClient,
                (LocationListener) this
        ).setResultCallback(new ResultCallback<Status>() {
            @Override
            public void onResult(Status status) {
                mRequestingLocationUpdates = false;
            }
        });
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
    //**** End: Setting Location ****//

    // Method to check database
    private void checkDatabase(final boolean firstRun) {
        Timber.d(TAG, "in checkDatabase");
        if (!mIsAppFirstLaunched) {
            if (showController > 0) {
                progressDialog = new MaterialDialog.Builder(getActivity())
                        .content(R.string.loading_vacancies)
                        .progress(true, 0)
                        .progressIndeterminateStyle(false)
                        .cancelable(false)
                        .show();
            } else {
                progressDialog = new MaterialDialog.Builder(getActivity())
                        .content(R.string.loading_data)
                        .progress(true, 0)
                        .progressIndeterminateStyle(false)
                        .cancelable(false)
                        .show();
            }
        } else {
            if (showController > 0) {
                if (progressDialog != null) {
                    progressDialog.setContent(R.string.loading_vacancies);
                }
            } else {
                if (progressDialog != null) {
                    progressDialog.setContent(R.string.loading_data);
                }
            }

        }


        boolean isOnline;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        isOnline = General.isOnline();
        if (!firstRun) {
            circleProgressBar.setVisibility(View.VISIBLE);
        }

        String temptKey = key + "_" + MAP_OF_SCHOOLS_DATABASE_TYPE + "_" + String.valueOf(STREAM_ID) + "_" + String.valueOf(COURSE_ID);
        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Timber.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + temptKey, 0);
        Timber.d(TAG, "cache lastApiCallTime " + String.valueOf(lastApiCallTime));

        long tempLastApiCallTime;
        if (timeRightNow != lastApiCallTime) {
            tempLastApiCallTime = lastApiCallTime + updateFrequency;
        } else {
            tempLastApiCallTime = timeRightNow - 1;
        }

        if (lastApiCallTime == 0) {
            Timber.d(TAG, "lastApiCallTime == 0");
            if (USER_LAT == 0 && USER_LON == 0) {
                if (firstRun) {
                    /*Do nothing*/
                } else {
                    setSnackbar(coordinatorLayout, "Could not find your location", "info");
                }
            } else {
                performTheCall(context, isOnline, firstRun);
            }
        } else {
            Timber.d(TAG, "cache tempLastApiCallTime " + String.valueOf(tempLastApiCallTime));
            if (timeRightNow != lastApiCallTime) {
                Timber.d(TAG, "New response called");
                if (timeRightNow > tempLastApiCallTime) {
                    Timber.d(TAG, "timeRightNow > tempLastApiCallTime");
                    if (USER_LAT == 0 && USER_LON == 0) {
                        if (firstRun) {
                            /*Do nothing*/
                        } else {
                            setSnackbar(coordinatorLayout, "Could not find your location", "info");
                        }
                    } else {
                        performTheCall(context, isOnline, firstRun);
                    }
                } else {
                    /*Cache*/
                    Timber.d(TAG, "Using cache 1");
                    usingSavedResponse(context);
                }
            } else {
                /*Cache*/
                Timber.d(TAG, "Using cache 2");
                usingSavedResponse(context);
            }
        }
    }

    private void performTheCall(final Context context, boolean isOnline, final boolean firstRun) {
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (!firstRun) {
                            circleProgressBar.setVisibility(GONE);
                            Timber.d(TAG, "volley Response circleProgressBar here ");
                        }
                        Timber.d(TAG, "Response " + response);
                        onResponseBody(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Timber.d(TAG, "Error on volley onErrorResponse " + volleyError.getMessage());
                        if (!firstRun) {
                            circleProgressBar.setVisibility(GONE);
                            Timber.d(TAG, "Error volley onErrorResponse circleProgressBar here ");
                        }
                        error = true;
                        usingSavedResponse(context);
                    }
                }) {

                    @Override
                    public String getBodyContentType() {
                        return "application/x-www-form-urlencoded; charset=UTF-8";
                    }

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

                        Timber.d(TAG, "user_id " + USER_ID);
                        Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        params.put("type", MAP_OF_SCHOOLS_DATABASE_TYPE);
                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_lan", String.valueOf(USER_LON));
                        params.put("stream_id", String.valueOf(STREAM_ID));
                        params.put("course_id", String.valueOf(COURSE_ID));

                        Timber.d(TAG, "type " + MAP_OF_SCHOOLS_DATABASE_TYPE);
                        Timber.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Timber.d(TAG, "user_lan " + String.valueOf(USER_LON));
                        Timber.d(TAG, "stream_id " + String.valueOf(STREAM_ID));
                        Timber.d(TAG, "course_id " + String.valueOf(COURSE_ID));
                        return params;
                    }
                };

                gZipRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Timber.d(TAG, "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_15_SECONDS;
                    }

                    @Override
                    public int getCurrentRetryCount() {
                        Timber.d(TAG, "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }

                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Timber.d(TAG, "retry called");
                        Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar(coordinatorLayout, "Something went wrong here, Please try again", "info");
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (!firstRun) {
                            circleProgressBar.setVisibility(GONE);
                            Timber.d(TAG, "volley Response circleProgressBar here ");
                        }
                        Timber.d(TAG, "Response " + response);
                        onResponseBody(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Timber.d(TAG, "Error on volley onErrorResponse " + volleyError.getMessage());
                        if (!firstRun) {
                            circleProgressBar.setVisibility(GONE);
                            Timber.d(TAG, "Error volley onErrorResponse circleProgressBar here ");
                        }
                        error = true;
                        usingSavedResponse(context);
                    }
                }) {

                    @Override
                    public String getBodyContentType() {
                        return "application/x-www-form-urlencoded; charset=UTF-8";
                    }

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

                        Timber.d(TAG, "user_id " + USER_ID);
                        Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        params.put("type", MAP_OF_SCHOOLS_DATABASE_TYPE);
                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_lan", String.valueOf(USER_LON));
                        params.put("stream_id", String.valueOf(STREAM_ID));
                        params.put("course_id", String.valueOf(COURSE_ID));

                        Timber.d(TAG, "type " + MAP_OF_SCHOOLS_DATABASE_TYPE);
                        Timber.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Timber.d(TAG, "user_lan " + String.valueOf(USER_LON));
                        Timber.d(TAG, "stream_id " + String.valueOf(STREAM_ID));
                        Timber.d(TAG, "course_id " + String.valueOf(COURSE_ID));
                        return params;
                    }
                };

                stringRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Timber.d(TAG, "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_15_SECONDS;
                    }

                    @Override
                    public int getCurrentRetryCount() {
                        Timber.d(TAG, "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }

                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Timber.d(TAG, "retry called");
                        Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar(coordinatorLayout, "Something went wrong here, Please try again", "info");
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            /// Backup Cached Use SavedPreference JSON ///
            Timber.d(TAG, "Backup Cached Use SavedPreference JSON");
            usingSavedResponse(context);
        }
    }

    private void usingSavedResponse(Context context) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String temptKey = key + "_" + MAP_OF_SCHOOLS_DATABASE_TYPE + "_" + String.valueOf(STREAM_ID) + "_" + String.valueOf(COURSE_ID);
        String response = sharedPreferences.getString(temptKey, defaultValue);
        Timber.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            if (!response.isEmpty()) {
                GsonBuilder builder = new GsonBuilder();
                Gson mGson = builder.create();

                guestMapOfSchoolsObjectModel = mGson.fromJson(response, GuestMapOfSchoolsObjectModel.class);
                error = guestMapOfSchoolsObjectModel.isError();
                errorMessage = guestMapOfSchoolsObjectModel.getErrorMessage();

                if (error == null) {
                    error = true;
                }

                if (guestMapOfSchoolsObjectModel != null) {
                    if (listGuestMapOfSchoolsModel != null) {
                        listGuestMapOfSchoolsModel.clear();
                    }
                    listGuestMapOfSchoolsModel = guestMapOfSchoolsObjectModel.getListOfGuestMapOfSchoolsModel();
                    Timber.d(TAG, "JSON listGuestMapOfSchoolsModel Response " + String.valueOf(listGuestMapOfSchoolsModel));
                    Timber.d(TAG, "JSON listGuestMapOfSchoolsModel Size " + String.valueOf(listGuestMapOfSchoolsModel.size()));
                    if (listGuestMapOfSchoolsModel != null) {
                        setupMarker(listGuestMapOfSchoolsModel);
                    } else {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                }
            } else {
                setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
            }
        }
    }

    private void onResponseBody(String response,
                                Context context) {
        if (!response.isEmpty()) {
            GsonBuilder builder = new GsonBuilder();
            Gson mGson = builder.create();

            String temptKey = key + "_" + MAP_OF_SCHOOLS_DATABASE_TYPE + "_" + String.valueOf(STREAM_ID) + "_" + String.valueOf(COURSE_ID);

            guestMapOfSchoolsObjectModel = mGson.fromJson(response, GuestMapOfSchoolsObjectModel.class);
            error = guestMapOfSchoolsObjectModel.isError();
            errorMessage = guestMapOfSchoolsObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if (USER_LAT == 0 || USER_LON == 0) {
                /*Do nothing*/
                Timber.d(TAG, "USER_LAT USER_LON is 0 ");
            }

            if (guestMapOfSchoolsObjectModel != null) {
                if (listGuestMapOfSchoolsModel != null) {
                    listGuestMapOfSchoolsModel.clear();
                }

                listGuestMapOfSchoolsModel = guestMapOfSchoolsObjectModel.getListOfGuestMapOfSchoolsModel();

                if (listGuestMapOfSchoolsModel != null) {
                    Timber.d(TAG, "JSON listGuestMapOfSchoolsModel Response " + String.valueOf(listGuestMapOfSchoolsModel));
                    Timber.d(TAG, "JSON listGuestMapOfSchoolsModel Size " + String.valueOf(listGuestMapOfSchoolsModel.size()));

                    if (listGuestMapOfSchoolsModel.size() > 0) {
                        Timber.d(TAG, "onResponseBody Saved response");
                        General.saveResponse(response, temptKey, context);
                        long timeRightNow = Calendar.getInstance().getTimeInMillis();
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putLong("api_call_time_" + temptKey, timeRightNow);
                        editor.apply();
                    }
                }

                if (listGuestMapOfSchoolsModel != null) {
                    setupMarker(listGuestMapOfSchoolsModel);
                } else {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                }
            } else {
                if (error == null) {
                    error = true;
                }
                setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
            }
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.fab_layer:
                // Display map type dialog
                showMapTypeDialog();
                break;

            case R.id.fab_location:
                // Get user position
                mCurrentLatitude = MY_CURRENT_LOCATION.getLatitude();
                mCurrentLongitude = MY_CURRENT_LOCATION.getLongitude();
                USER_LAT = mCurrentLatitude;
                USER_LON = mCurrentLongitude;
                getUserPosition(mCurrentLatitude, mCurrentLongitude);
                break;

            case R.id.fab_button_1: {
                // Show all
                imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_all);
                fabMenu.close(true);
                fabFilter.show(true);
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                if (showController > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_all_nearest";
                    setSnackbar(coordinatorLayout, "Showing all vacancies on map", "info");
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "map_all_nearest";
                    setSnackbar(coordinatorLayout, "Showing schools and institutes on map", "info");
                }
                checkDatabase(false);
            }
            break;

            case R.id.fab_button_2: {
                imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_filter_by_stream);
                fabMenu.close(true);
                fabFilter.show(true);
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                // Filter by stream
                if (showController > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_stream_nearest";
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "map_stream_nearest";
                }

                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select stream");
                intent.putExtra("select", "stream");
                intent.putExtra("type", "all");
                intent.putExtra("id", 0);
                startActivityForResult(intent, REQUEST_FILTER_STREAM);
                Timber.d(TAG, "FAB fab_button_2 Clicked");
            }
            break;

            case R.id.fab_button_3: {
                imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_filter_by_course);
                fabMenu.close(true);
                fabFilter.show(true);
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                // Filter by course
                if (showController > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_course_nearest";
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "map_course_nearest";
                }

                Intent intent = new Intent(getActivity(), FilterActivity.class);
                startActivityForResult(intent, REQUEST_FILTER_COURSE);
                Timber.d(TAG, "FAB fab_button_3 Clicked");
            }
            break;

            case R.id.fab_button_4: {
                imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_filter_by_my_subjects);
                // Show my subjects vacancies
                fabMenu.close(true);
                fabFilter.show(true);
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                if (HAS_JOB_PROFILE > 0) {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "vacancy_map_my_subjects_nearest";
                    setSnackbar(coordinatorLayout, "Showing vacancies related to your subjects on map", "info");
                } else {
                    AlertDialog.Builder builder = new AlertDialog.Builder(
                            getActivity());
                    builder.setTitle("No job profile");
                    builder.setMessage("You have'nt created a job profile yet. " +
                            "Would you like to create one right now ?");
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
                                    Intent intentYourApplications = new Intent(getActivity(), ApplicationsActivity.class);
                                    intentYourApplications.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    intentYourApplications.putExtra("pager_position", 2);
                                    startActivity(intentYourApplications);
                                    getActivity().finish();
                                }
                            });
                    builder.show();
                }
            }
            break;
        }
    }

    // Method to get user position
    public void getUserPosition(double latitude, double longitude) {
        // Check distance between user position and default position
        Location.distanceBetween(latitude, longitude,
                Utils.ARG_DEFAULT_LATITUDE, Utils.ARG_DEFAULT_LONGITUDE, mCheckDistances);

        if ((mCheckDistances[0] / 1000) > Utils.ARG_MAX_DISTANCE) {
            MY_CURRENT_LOCATION = new Location("");
            MY_CURRENT_LOCATION.setLatitude(Utils.ARG_DEFAULT_LATITUDE);
            MY_CURRENT_LOCATION.setLongitude(Utils.ARG_DEFAULT_LONGITUDE);
            mCurrentLatitude = MY_CURRENT_LOCATION.getLatitude();
            mCurrentLongitude = MY_CURRENT_LOCATION.getLongitude();

            USER_LAT = mCurrentLatitude;
            USER_LON = mCurrentLongitude;

            if (mLocationResultStatus == Activity.RESULT_CANCELED) {
                // showSnackbar(getString(R.string.gps_not_enabled_alert));
            } else {
                //  showSnackbar(getString(R.string.distance_alert));
            }
        } else {
            mCurrentLatitude = latitude;
            mCurrentLongitude = longitude;
        }

        // Move camera to user position
        /*CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                new LatLng(mCurrentLatitude, mCurrentLongitude),
                Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
        mMap.animateCamera(cameraUpdate);*/

        this.getActivity().runOnUiThread(new Runnable() {
            public void run() {
                if (mMap != null) {
                    CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                            new LatLng(mCurrentLatitude, mCurrentLongitude),
                            Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
                    mMap.animateCamera(cameraUpdate);
                }
            }
        });

        Timber.d(TAG, "in getUserPosition");
        checkDatabase(mIsAppFirstLaunched);
    }

    // Method to display map type dialog
    public void showMapTypeDialog() {
        new MaterialDialog.Builder(getContext())
                .title(R.string.dialog_map_type_title)
                .items(R.array.map_types)
                .itemsCallbackSingleChoice(mSelectedMapType,
                        new MaterialDialog.ListCallbackSingleChoice() {
                            @Override
                            public boolean onSelection(MaterialDialog dialog,
                                                       View view, int selectedIndex, CharSequence text) {
                                mSelectedMapType = selectedIndex;
                                setMapType(mSelectedMapType);
                                return true;
                            }
                        }).positiveText(R.string.select)
                .show();
    }

    @Override
    public void onLocationChanged(Location location) {
        MY_CURRENT_LOCATION = location;
        USER_LAT = MY_CURRENT_LOCATION.getLatitude();
        USER_LON = MY_CURRENT_LOCATION.getLongitude();
        if (mIsAppFirstLaunched) {
            USER_LAT = MY_CURRENT_LOCATION.getLatitude();
            USER_LON = MY_CURRENT_LOCATION.getLongitude();
            getUserPosition(MY_CURRENT_LOCATION.getLatitude(), MY_CURRENT_LOCATION.getLongitude());
            //new SyncGetLocations().execute();
            showFab();

            // Condition after get current location it not search again
            stopLocationUpdates();
        }
    }

    // Asynctask class to load location data from database
    public class SyncGetLocations extends AsyncTask<Void, Void, Void> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // If this is not the first time app launched, set up and display progress dialog
            if (!mIsAppFirstLaunched) {
                if (showController > 0) {
                    progressDialog = new MaterialDialog.Builder(getActivity())
                            .content(R.string.loading_vacancies)
                            .progress(true, 0)
                            .progressIndeterminateStyle(false)
                            .cancelable(false)
                            .show();
                } else {
                    progressDialog = new MaterialDialog.Builder(getActivity())
                            .content(R.string.loading_data)
                            .progress(true, 0)
                            .progressIndeterminateStyle(false)
                            .cancelable(false)
                            .show();
                }
            } else {
                if (showController > 0) {
                    if (progressDialog != null) {
                        progressDialog.setContent(R.string.loading_vacancies);
                    }
                } else {
                    if (progressDialog != null) {
                        progressDialog.setContent(R.string.loading_data);
                    }
                }

            }
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            // Get data from database
            checkDatabase(true);
            return null;
        }

        @Override
        public void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // Set data to adapter
            //mAdapter.updateList(mLocationIds, mLocationNames,
            //        mLocationAddresses, mLocationDistancesString, mLocationImages);
            // Set adapter to recycler view
            // mList.setAdapter(mAdapter);
            // if this is the first time app launched, than set it to false
            if (mIsAppFirstLaunched) {
                mIsAppFirstLaunched = false;
            }

            if (progressDialog != null) {
                progressDialog.dismiss();
            }
            // Set up map after getting location data from database
            setupMarker(listGuestMapOfSchoolsModel);
        }
    }

    // Method to set up location markers
    private void setupMarker(List<GuestMapOfSchoolsModel> listGuestMapOfSchoolsModel) {
        if (progressDialog != null) {
            progressDialog.dismiss();
        }

        if (mMap == null) {
            /*Do nothing*/
        } else {
            // Clear map before displaying marker
            mMap.clear();
            // Add marker to all locations
            if (listGuestMapOfSchoolsModel == null) {
                /*Do nothing*/
            } else {
                if (showController > 0) {
                    CustomInfoWindowGoogleMap customInfoWindow = new CustomInfoWindowGoogleMap(getActivity());
                    mMap.setInfoWindowAdapter(customInfoWindow);
                } else {
                    CustomInfoWindowGoogleMap customInfoWindow = new CustomInfoWindowGoogleMap(getActivity());
                    mMap.setInfoWindowAdapter(customInfoWindow);
                }

                listSize = listGuestMapOfSchoolsModel.size();
                for (int i = 0; i < listGuestMapOfSchoolsModel.size(); i++) {
                    GuestMapOfSchoolsModel guestMapOfSchoolsModel = listGuestMapOfSchoolsModel.get(i);
                    final int guestSchoolId = guestMapOfSchoolsModel.getGuestSchoolId();
                    int courseId = guestMapOfSchoolsModel.getCourseId();
                    final String address = guestMapOfSchoolsModel.getAddress();
                    int isCoaching = guestMapOfSchoolsModel.getIsCoaching();
                    final String schoolTitle = guestMapOfSchoolsModel.getSchoolTitle();
                    final double schoolLat = guestMapOfSchoolsModel.getSchoolLat();
                    final double schoolLan = guestMapOfSchoolsModel.getSchoolLan();
                    String courseImageLink = guestMapOfSchoolsModel.getCourseImageLink();
                    int marker = 0;
                    if (isCoaching > 0) {
                        marker = R.mipmap.ic_marker_coaching_classes;
                        Marker locationMarker = mMap.addMarker(new MarkerOptions()
                                .position(new LatLng(schoolLat, schoolLan))
                                .icon(BitmapDescriptorFactory.fromResource(marker))
                                .snippet(address)
                                .title(schoolTitle));

                        if (showController > 0) {
                            locationMarker.showInfoWindow();
                        } else {
                            /*Do nothing*/
                        }

                        mLocationIdsOnMarkers.put(locationMarker.getId(), String.valueOf(guestSchoolId));
                    } else {
                        if (getActivity() != null) {
                            Glide.with(getActivity())
                                    .asBitmap()
                                    .load(courseImageLink)
                                    .apply(new RequestOptions()
                                            .dontTransform())
                                    .into(new SimpleTarget<Bitmap>() {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            final float scale = getContext().getResources().getDisplayMetrics().density;
                                            int pixels = (int) (25 * scale + 0.5f);
                                            Bitmap bitmap = Bitmap.createScaledBitmap(resource, pixels, pixels, true);
                                            BitmapDescriptor icon = BitmapDescriptorFactory.fromBitmap(bitmap);

                                            Marker locationMarker = mMap.addMarker(new MarkerOptions()
                                                    .position(new LatLng(schoolLat, schoolLan))
                                                    .icon(icon)
                                                    .snippet(address)
                                                    .title(schoolTitle));

                                            if (showController > 0) {

                                                locationMarker.showInfoWindow();
                                            }

                                            mLocationIdsOnMarkers.put(locationMarker.getId(), String.valueOf(guestSchoolId));
                                        }
                                    });

                            /*Glide.with(getActivity())
                                    .asBitmap()
                                    .load(courseImageLink)
                                    .apply(new RequestOptions()
                                            .dontTransform())
                                    .into(new Target<Bitmap>() {
                                        @Override
                                        public void onStart() {

                                        }

                                        @Override
                                        public void onStop() {

                                        }

                                        @Override
                                        public void onDestroy() {

                                        }

                                        @Override
                                        public void onLoadStarted(@Nullable Drawable placeholder) {

                                        }

                                        @Override
                                        public void onLoadFailed(@Nullable Drawable errorDrawable) {

                                        }

                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            final float scale = getContext().getResources().getDisplayMetrics().density;
                                            int pixels = (int) (25 * scale + 0.5f);
                                            Bitmap bitmap = Bitmap.createScaledBitmap(resource, pixels, pixels, true);
                                            BitmapDescriptor icon = BitmapDescriptorFactory.fromBitmap(bitmap);

                                            Marker locationMarker = mMap.addMarker(new MarkerOptions()
                                                    .position(new LatLng(schoolLat, schoolLan))
                                                    .icon(icon)
                                                    .snippet(address)
                                                    .title(schoolTitle));

                                            if (showController > 0) {

                                                locationMarker.showInfoWindow();
                                            }

                                            mLocationIdsOnMarkers.put(locationMarker.getId(), String.valueOf(guestSchoolId));
                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {

                                        }

                                        @Override
                                        public void getSize(@NonNull SizeReadyCallback cb) {

                                        }

                                        @Override
                                        public void removeCallback(@NonNull SizeReadyCallback cb) {

                                        }

                                        @Override
                                        public void setRequest(@Nullable com.bumptech.glide.request.Request request) {

                                        }

                                        @Nullable
                                        @Override
                                        public com.bumptech.glide.request.Request getRequest() {
                                            return null;
                                        }
                                    });*/
                        } else {
                            /*Do nothing*/
                        }
                    }

                   /* Marker locationMarker = mMap.addMarker(new MarkerOptions()
                            .position(new LatLng(schoolLat, schoolLan))
                            .icon(BitmapDescriptorFactory.fromResource(marker))
                            .snippet(address)
                            .title(schoolTitle));
                    mLocationIdsOnMarkers.put(locationMarker.getId(), String.valueOf(guestSchoolId));*/
                }

                showFab();

                if (mMap != null) {
                    CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                            new LatLng(mCurrentLatitude, mCurrentLongitude),
                            Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
                    mMap.animateCamera(cameraUpdate);
                }

                if (circleProgressBar.getVisibility() == View.VISIBLE) {
                    circleProgressBar.setVisibility(GONE);
                }

                if (showController > 0) {
                    Timber.d(TAG, "Reached end of vacancy map markers list");
                    if (listSize == 0) {
                        setSnackbar(coordinatorLayout, "Could'nt find any open vacancies near you", "info");
                    } else if (listSize == 1) {
                        setSnackbar(coordinatorLayout, "Found just " + String.valueOf(listSize) + " vacancy near you", "info");
                    } else {
                        setSnackbar(coordinatorLayout, "Found " + String.valueOf(listSize) + " vacancies near you", "info");
                    }
                } else {
                    Timber.d(TAG, "Reached end of vacancy map markers list");
                    if (listSize == 0) {
                        if (firstRun == 0) {
                            firstRun = 1;
                            checkLocation();
                            Timber.d(TAG, "Reached checkLocation HERE");
                        } else {
                            setSnackbar(coordinatorLayout, "Could'nt find any institutes near you", "info");
                        }
                    } else if (listSize == 1) {
                        setSnackbar(coordinatorLayout, "Found just " + String.valueOf(listSize) + " institute near you", "info");
                    } else {
                        setSnackbar(coordinatorLayout, "Found " + String.valueOf(listSize) + " institutes near you", "info");
                    }
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mMap != null) {
            mMap.clear();
        }
        mMap = null;
    }

    // Method to display share dialog
    private void askPermissionDialog() {
        MaterialDialog dialog = new MaterialDialog.Builder(getActivity())
                .backgroundColorRes(ColorProvider.ColorLight(USER_SUB_ACCOUNT_TYPE))
                .titleColorRes(R.color.ColorPrimaryText)
                .contentColorRes(R.color.ColorPrimaryText)
                .positiveColorRes(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))
                .negativeColorRes(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))
                .title(R.string.permission)
                .content(R.string.request_location)
                .positiveText(R.string.open_permission)
                .negativeText(R.string.close_app)
                .cancelable(false)
                .callback(new MaterialDialog.ButtonCallback() {
                    @TargetApi(Build.VERSION_CODES.M)
                    @Override
                    public void onPositive(MaterialDialog dialog) {
                        requestPermissions(new String[]{ACCESS_FINE_LOCATION},
                                REQUEST_ACCESS_FINE_LOCATION);
                    }

                    @Override
                    public void onNegative(MaterialDialog dialog) {
                        // Close dialog when Cancel button clicked
                        dialog.dismiss();
                    }
                }).build();
        // Show dialog
        dialog.show();
    }

    // Method to display setting dialog
    private void permissionSettingDialog() {
        MaterialDialog dialog = new MaterialDialog.Builder(getActivity())
                .backgroundColorRes(ColorProvider.ColorLight(USER_SUB_ACCOUNT_TYPE))
                .titleColorRes(R.color.ColorPrimaryText)
                .contentColorRes(R.color.ColorPrimaryText)
                .negativeColorRes(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))
                .title(R.string.permission)
                .content(R.string.request_location_permission)
                .negativeText(R.string.close_app)
                .cancelable(false)
                .callback(new MaterialDialog.ButtonCallback() {
                    @Override
                    public void onNegative(MaterialDialog dialog) {
                        // Close dialog when Cancel button clicked
                        dialog.dismiss();
                    }
                }).build();
        // Show dialog
        dialog.show();
    }

    @Override
    public void onStart() {
        super.onStart();
        Timber.d(TAG, "onStart");
        if (checkGooglePlayService()) {
            if (mGoogleApiClient != null) {
                mGoogleApiClient.connect();
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Timber.d(TAG, "onPause");
        // Stop location updates to save battery, but don't disconnect the GoogleApiClient object.
        if (checkGooglePlayService()) {
            // Stop location updates to save battery,
            // but don't disconnect the GoogleApiClient object.
            if (mGoogleApiClient.isConnected()) {
                stopLocationUpdates();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Timber.d(TAG, "onResume");
        if (checkGooglePlayService()) {
            if (mGoogleApiClient.isConnected() && mFlagGranted) {
                startLocationUpdates();
            }
        }

        if (mMap != null) {
            CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                    new LatLng(mCurrentLatitude, mCurrentLongitude),
                    Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
            mMap.animateCamera(cameraUpdate);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        Timber.d(TAG, "onStop");
        if (checkGooglePlayService()) {
            if (mGoogleApiClient.isConnected()) {
                mGoogleApiClient.disconnect();
            }
        }

        if (progressDialog != null) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }

    /**
     * Runs when a GoogleApiClient object successfully connects.
     */
    @Override
    public void onConnected(Bundle connectionHint) {
        Timber.d(TAG, "Wait until user position");
    }

    @Override
    public void onInfoWindowClick(Marker marker) {
        Timber.d(TAG, "onInfoWindowClick " + marker.getTitle());
        // Open ActivityDetail and pass location id
        if (showController > 0) {
            int vacancyId = Integer.parseInt(mLocationIdsOnMarkers.get(marker.getId()));
            Intent detailIntent = new Intent(getActivity(), CreateEditViewJobPostingActivity.class);
            detailIntent.putExtra("type", "view");
            /*detailIntent.putExtra("activity_title",marker.getTitle());*/
            detailIntent.putExtra("vacancy_id", vacancyId);
            startActivity(detailIntent);
        } else {
            GUEST_SCHOOL_ID = Integer.parseInt(mLocationIdsOnMarkers.get(marker.getId()));
            GUEST_SCHOOL_NAME = marker.getTitle();
            Intent detailIntent = new Intent(getActivity(), SchoolActivity.class);
            detailIntent.putExtra("type", "view");
            detailIntent.putExtra("activity_title", marker.getTitle());
            detailIntent.putExtra("guest_school_id", GUEST_SCHOOL_ID);
            detailIntent.putExtra("guest_school_name", GUEST_SCHOOL_NAME);
            startActivity(detailIntent);
        }
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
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
}
