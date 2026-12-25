package in.thinktek.aayaa.ui.fragment.guestSchool;


import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_LOCATION_OF_SCHOOL;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_NAME;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.GuestSchoolLocationModel;
import in.thinktek.aayaa.model.GuestSchoolLocationObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

/**
 * A simple {@link Fragment} subclass.
 */
public class GuestSchoolLocationFragment extends Fragment implements OnMapReadyCallback,
        GoogleMap.OnInfoWindowClickListener {

    private View view;
    private FloatingActionButton mFabDirection;
    private SupportMapFragment mMapFragment;
    private GoogleMap mMap;
    private ProgressDialog progressDialog;
    public static final String TAG = GuestSchoolLocationFragment.class.getSimpleName();
    private int mSelectedMapType;
    double schoolLat, schoolLon;
    View coordinatorLayout;
    public Snackbar snackbar;
    SharedPreferences sharedPreferences;
    private static String userId = USER_ID;
    private int updateFrequency = 10000; // 10 sec

    public GuestSchoolLocationFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if(view != null){
            ViewGroup parent = (ViewGroup) view.getParent();
            if(parent != null){
                parent.removeView(view);
            }
        }try{
            view = inflater.inflate(R.layout.fragment_guest_location, container, false);
            // Inflate the layout for this fragment
        }catch (InflateException e){
            /* Map Already there */
            Log.d(TAG, "catch error");
        }

        mFabDirection = view.findViewById(R.id.fab_directions);
        mMapFragment = (SupportMapFragment) this.getChildFragmentManager().findFragmentById(R.id.map);

        // Set default map type
        mSelectedMapType = Utils.ARG_DEFAULT_MAP_TYPE;

        // Set up map
        mMapFragment.getMapAsync(this);

        coordinatorLayout = getActivity().findViewById(android.R.id.content);
        
        // Hide fab button first
        //hideFab();

        // Set listener to fab buttons
        mFabDirection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri gmmIntentUri = Uri.parse("google.navigation:q="+String.valueOf(schoolLat)+","+String.valueOf(schoolLon)); // "google.navigation:q=28.5675,77.3260"
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            }
        });

        fetchGuestSchoolLocation(getActivity());
        return view;
    }

    private void fetchGuestSchoolLocation(Context mContext) {
        progressDialog = new ProgressDialog(mContext);
        progressDialog.setMessage("Downloading ....");
        progressDialog.setTitle("Fetching your institute location");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        final Context context = getActivity();
        if (isOnline()) {
            String url = URL_API + SCHOOL_LOCATION_OF_SCHOOL;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            final String key = "jsonGuestSchoolLocation" +"_"+ SCHOOL_LOCATION_OF_SCHOOL +"_"+ String.valueOf(GUEST_SCHOOL_ID);

            sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
            userId = sharedPreferences.getString("user_id", "1");

            long timeRightNow = Calendar.getInstance().getTimeInMillis();
            Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
            long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + key, 0);

            long tempLastApiCallTime;
            if (timeRightNow != lastApiCallTime) {
                tempLastApiCallTime = lastApiCallTime + updateFrequency;
            } else {
                tempLastApiCallTime = timeRightNow - 1;
            }

            if(lastApiCallTime == 0){
                Log.d(TAG, "lastApiCallTime == 0");
                performTheCall(context,url,key);
            }else{
                Log.d(TAG, "cache tempLastApiCallTime " + String.valueOf(tempLastApiCallTime));
                if (timeRightNow != lastApiCallTime) {
                    Log.d(TAG, "New response called");
                    if (timeRightNow > tempLastApiCallTime) {
                        Log.d(TAG, "timeRightNow > tempLastApiCallTime");
                        performTheCall(context,url,key);
                    } else {
                        /*Cache*/
                        Log.d(TAG, "Using cache 1");
                        usingSavedResponse(context,key);
                    }
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 2");
                    usingSavedResponse(context,key);
                }
            }
        }else{
            setSnackbar("Unable to get institute location. Please try again", "info");
            progressDialog.dismiss();
        }
    }

    private void performTheCall(final Context context, String url, final String key){
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {

                    Log.d(TAG, "Response SCHOOL_LOCATION_OF_SCHOOL " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    GuestSchoolLocationModel guestSchoolLocationModel;

                    if (!response.isEmpty()) {
                        General.saveResponse(response, key, context);
                        GuestSchoolLocationObjectModel guestSchoolLocationObjectModel = mGson.fromJson(response, GuestSchoolLocationObjectModel.class);
                        error = guestSchoolLocationObjectModel.isError();
                        if (error) {
                            setSnackbar("Unable to get institute location. Please try again", "info");
                            progressDialog.dismiss();
                        } else {
                            guestSchoolLocationModel = guestSchoolLocationObjectModel.getGuestSchoolLocationModel();
                            if (guestSchoolLocationModel != null) {
                                schoolLat = guestSchoolLocationModel.getGuestSchoolLat();
                                schoolLon = guestSchoolLocationModel.getGuestSchoolLon();

                                setViews(context);
                                progressDialog.dismiss();
                            } else {
                                setSnackbar("Unable to get institute location. Please try again", "info");
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Unable to get institute location. Please try again", "info");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to get institute location. Please try again", "info");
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

                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
            MySingleton.getInstance(getActivity()).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {

                    Log.d(TAG, "Response SCHOOL_LOCATION_OF_SCHOOL " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    GuestSchoolLocationModel guestSchoolLocationModel;

                    if (!response.isEmpty()) {
                        General.saveResponse(response, key, context);
                        GuestSchoolLocationObjectModel guestSchoolLocationObjectModel = mGson.fromJson(response, GuestSchoolLocationObjectModel.class);
                        error = guestSchoolLocationObjectModel.isError();
                        if (error) {
                            setSnackbar("Unable to get institute location. Please try again", "info");
                            progressDialog.dismiss();
                        } else {
                            guestSchoolLocationModel = guestSchoolLocationObjectModel.getGuestSchoolLocationModel();
                            if (guestSchoolLocationModel != null) {
                                schoolLat = guestSchoolLocationModel.getGuestSchoolLat();
                                schoolLon = guestSchoolLocationModel.getGuestSchoolLon();

                                setViews(context);
                                progressDialog.dismiss();
                            } else {
                                setSnackbar("Unable to get institute location. Please try again", "info");
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Unable to get institute location. Please try again", "info");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to get institute location. Please try again", "info");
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

                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
            MySingleton.getInstance(getActivity()).addToRequestQueue(stringRequest);
        }
    }

    private void usingSavedResponse(Context context,String key) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        String defaultValue = "Empty";
        String response = sharedPreferences.getString(key, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            if (!response.isEmpty()) {
                GsonBuilder builder = new GsonBuilder();
                Gson mGson = builder.create();

                boolean error;
                GuestSchoolLocationModel guestSchoolLocationModel;

                GuestSchoolLocationObjectModel guestSchoolLocationObjectModel = mGson.fromJson(response, GuestSchoolLocationObjectModel.class);
                error = guestSchoolLocationObjectModel.isError();
                if (error) {
                    setSnackbar("Unable to get institute location. Please try again", "info");
                    progressDialog.dismiss();
                } else {
                    guestSchoolLocationModel = guestSchoolLocationObjectModel.getGuestSchoolLocationModel();
                    if (guestSchoolLocationModel != null) {
                        schoolLat = guestSchoolLocationModel.getGuestSchoolLat();
                        schoolLon = guestSchoolLocationModel.getGuestSchoolLon();

                        setViews(context);
                        progressDialog.dismiss();
                    } else {
                        setSnackbar("Unable to get institute location. Please try again", "info");
                        progressDialog.dismiss();
                    }
                }
            }else{
                setSnackbar("There was a problem communicating with " + APP_NAME +
                        "'s server. Please try again", "warning");
            }
        }
    }

    public void setViews(Context context) {
        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("guest")){
            Marker locationMarker = mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(schoolLat, schoolLon))
                    .title(GUEST_SCHOOL_NAME));
            locationMarker.showInfoWindow();

            CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                    new LatLng(schoolLat, schoolLon),
                    Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
            mMap.animateCamera(cameraUpdate);
        }else{
            Marker locationMarker = mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(schoolLat, schoolLon))
                    .title(SCHOOL_NAME));
            locationMarker.showInfoWindow();

            CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(
                    new LatLng(schoolLat, schoolLon),
                    Utils.ARG_DEFAULT_MAP_ZOOM_LEVEL);
            mMap.animateCamera(cameraUpdate);
        }
    }
    
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnInfoWindowClickListener(this);
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setMapToolbarEnabled(false);
    }

    @Override
    public void onInfoWindowClick(Marker marker) {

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
}
