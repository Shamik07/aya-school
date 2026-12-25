package in.thinktek.aayaa.tools;

/**
 * Created by Shamik on 08-05-2017.
 */

import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.LOCATION_GPS_COORDINATES;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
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
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStaff;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStudent;

public class GpsService extends Service {

    private static final String TAG = GpsService.class.getSimpleName();

    private LocationListener listener;
    private LocationManager locationManager;
    private static final int FIVE_MINUTES = 1000 * 60 * 5; // 1000 * 60 * 5 = 5 mins;
    private static final int MINIMUM_DISTANCE = 5;
    private double longitude, latitude;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {

        Log.d(TAG, "onCreate GPS_Service");

        listener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                Intent i = new Intent("location_update");
                i.putExtra("coordinates", location.getLongitude() + " " + location.getLatitude());
                sendBroadcast(i);

                longitude = location.getLongitude();
                latitude = location.getLatitude();

                USER_LAT = location.getLatitude();
                USER_LON = location.getLongitude();

                sendGpsToServer(longitude, latitude);

                Log.d(TAG, "onLocationChanged GPS_Service");
            }

            @Override
            public void onStatusChanged(String s, int i, Bundle bundle) {
                Log.d(TAG, "onStatusChanged GPS_Service");
            }

            @Override
            public void onProviderEnabled(String s) {
                Log.d(TAG, "onProviderEnabled GPS_Service");
            }

            @Override
            public void onProviderDisabled(String s) {
                Intent i = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                Log.d(TAG, "onProviderDisabled GPS_Service");
                startActivity(i);
            }
        };

        locationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);

        if (Build.VERSION.SDK_INT > 21) {
            if (locationManager.getAllProviders().contains(LocationManager.GPS_PROVIDER)) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, FIVE_MINUTES, MINIMUM_DISTANCE, listener);
            } else if (locationManager.getAllProviders().contains(LocationManager.NETWORK_PROVIDER)) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, FIVE_MINUTES, MINIMUM_DISTANCE, listener);
            }
        } else {
            Log.d(TAG, "Build.VERSION.SDK_INT <= 21 GPS_Service");

            Log.d(TAG, "onDestroy GPS_Service" + locationManager.getAllProviders());

            // getting GPS status
            boolean isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

            // getting network status
            boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (!isGPSEnabled && !isNetworkEnabled) {
                // no network provider is enabled
                turnGPSOn();
            } else {
                if (isNetworkEnabled) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, FIVE_MINUTES, MINIMUM_DISTANCE, listener);
                }
                // if GPS Enabled get lat/long using GPS Services
                if (isGPSEnabled) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, FIVE_MINUTES, MINIMUM_DISTANCE, listener);
                }
            }
        }
    }

    private void turnGPSOn() {
        String provider = Settings.Secure.getString(getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);

        if (!provider.contains("gps")) {
            final Intent poke = new Intent();
            poke.setClassName("com.android.settings", "com.android.settings.widget.SettingsAppWidgetProvider");
            poke.addCategory(Intent.CATEGORY_ALTERNATIVE);
            poke.setData(Uri.parse("3"));
            sendBroadcast(poke);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy GPS_Service");
        if (locationManager != null) {
            Log.d(TAG, "onDestroy locationManager NOT NULL GPS_Service");
            //noinspection MissingPermission
            locationManager.removeUpdates(listener);
        }
    }


    private void sendGpsToServer(final double longitude, final double latitude) {
        AyaRealtimeNode databaseReferenceMain, databaseReferenceSchoolBus,
                databaseReferenceSchoolBusLocation, databaseReferenceStudent,
                databaseReferenceStudentLocation;

        this.longitude = longitude;
        this.latitude = latitude;
        SharedPreferences sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false); //
        int guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);

        if (gpsRecord) {

            /*Staff*/
            Gson gsonStaff = new Gson();
            String registrationAccountStaffString =
                    sharedPreferences.getString("registration_account_staff", "default");
            RegistrationAccountStaff registrationAccountStaff = gsonStaff.fromJson(registrationAccountStaffString,
                    RegistrationAccountStaff.class);

            if (!registrationAccountStaffString.equalsIgnoreCase("default")) {
                int isBusDriver = registrationAccountStaff.getIsBusDriver();
                if (isBusDriver > 0) {
                    int schoolBusId = registrationAccountStaff.getSchoolBusId();
                    databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
                    databaseReferenceSchoolBus = databaseReferenceMain.
                            child("guest_school_id_" + String.valueOf(guestSchoolId))
                            .child("school_bus")
                            .child("school_bus_id_" + String.valueOf(schoolBusId));

                    databaseReferenceSchoolBusLocation = databaseReferenceSchoolBus.child("location");
                    databaseReferenceSchoolBusLocation.child("lat").setValue(USER_LAT);
                    databaseReferenceSchoolBusLocation.child("lon").setValue(USER_LON);
                }
            }

            /*Student*/
            Gson gsonStudent = new Gson();
            String registrationAccountStudentString =
                    sharedPreferences.getString("registration_account_student", "default");
            RegistrationAccountStudent registrationAccountStudent = gsonStudent.fromJson(registrationAccountStudentString,
                    RegistrationAccountStudent.class);

            if (!registrationAccountStudentString.equalsIgnoreCase("default")) {
                boolean trackLocation = registrationAccountStudent.isTrackLocation();
                if (trackLocation) {
                    int studentId = registrationAccountStudent.getStudentId();
                    databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
                    databaseReferenceStudent = databaseReferenceMain.
                            child("guest_school_id_" + String.valueOf(guestSchoolId))
                            .child("student")
                            .child("student_id_" + String.valueOf(studentId));

                    databaseReferenceStudentLocation = databaseReferenceStudent.child("location");
                    databaseReferenceStudentLocation.child("lat").setValue(USER_LAT);
                    databaseReferenceStudentLocation.child("lon").setValue(USER_LON);
                }
            }

            Log.d(TAG, "gpsRecord true ");
            String url = URL_API + LOCATION_GPS_COORDINATES;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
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

                        params.put("lat", String.valueOf(latitude));
                        Log.d(TAG, "lat is " + String.valueOf(latitude));
                        params.put("lan", String.valueOf(longitude));
                        Log.d(TAG, "lan is " + String.valueOf(longitude));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(MyApplication.getAppContext()).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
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

                        params.put("lat", String.valueOf(latitude));
                        Log.d(TAG, "lat is " + String.valueOf(latitude));
                        params.put("lan", String.valueOf(longitude));
                        Log.d(TAG, "lan is " + String.valueOf(longitude));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(MyApplication.getAppContext()).addToRequestQueue(stringRequest);
            }
        }
    }
}