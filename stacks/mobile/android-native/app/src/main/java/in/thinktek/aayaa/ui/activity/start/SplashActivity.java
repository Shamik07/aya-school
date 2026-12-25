package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.APP_UPDATE_AVAILABLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.demo.DemoSessionBootstrap;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;

public class SplashActivity extends AppCompatActivity {

    Boolean firstRun;
    SharedPreferences sharedPreferences;
    int waitTime;
    final int PLAY_SERVICES_RESOLUTION_REQUEST = 9000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        setContentView(R.layout.activity_splash);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        firstRun = sharedPreferences.getBoolean("first_run", true);
        if(firstRun){
            waitTime = 2000;
        }else{
            waitTime = 0;
        }

        createNotificationChannels();

        if (DemoSessionBootstrap.handleDebugIntentIfPresent(this, getIntent())) {
            return;
        }

        if (FirebaseServiceAdapter.shouldRequirePlayServices(this)) {
            GoogleApiAvailability api = GoogleApiAvailability.getInstance();
            int resultCode = api.isGooglePlayServicesAvailable(this);
            if (resultCode != ConnectionResult.SUCCESS) {
                api.makeGooglePlayServicesAvailable(this);

                if (api.isUserResolvableError(resultCode)) {
                    android.app.Dialog dialog = api.getErrorDialog(this, resultCode, PLAY_SERVICES_RESOLUTION_REQUEST);
                    if (dialog != null) {
                        dialog.show();
                    }
                } else {
                    Toast.makeText(getApplicationContext(), "This device is not supported.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
                return;
            }
        }
        new Loading().execute();
    }

    private void createNotificationChannels() {
        // critical major important moderate low casual social
        createNotificationChannel(getString(R.string.notification_channel_critical), getString(R.string.notification_channel_description_critical), getString(R.string.notification_channel_id_critical));
        createNotificationChannel(getString(R.string.notification_channel_major), getString(R.string.notification_channel_description_major), getString(R.string.notification_channel_id_major));
        createNotificationChannel(getString(R.string.notification_channel_important), getString(R.string.notification_channel_description_important), getString(R.string.notification_channel_id_important));
        createNotificationChannel(getString(R.string.notification_channel_moderate), getString(R.string.notification_channel_description_moderate), getString(R.string.notification_channel_id_moderate));
        createNotificationChannel(getString(R.string.notification_channel_low), getString(R.string.notification_channel_description_low), getString(R.string.notification_channel_id_low));
        createNotificationChannel(getString(R.string.notification_channel_casual), getString(R.string.notification_channel_description_casual), getString(R.string.notification_channel_id_casual));
        createNotificationChannel(getString(R.string.notification_channel_social), getString(R.string.notification_channel_description_social), getString(R.string.notification_channel_id_social));
    }

    private void createNotificationChannel(String channelName, String channelDescription, String channelId) {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(channelDescription);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    // Asynctask class to process loading in background
    public class Loading extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {

            try {
                Thread.sleep(waitTime);
            }catch(InterruptedException ie){
                ie.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // When progress finished, open AayaaSplashActivity
            if (APP_UPDATE_AVAILABLE) {
                Intent intent = new Intent(getApplicationContext(), UpdateCheckActivity.class);
                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);
                finish();
            }else{
                Intent homeIntent;
                if(firstRun){
                    homeIntent = new Intent(getApplicationContext(), AayaaSplashActivity.class);
                }else{
                    homeIntent = new Intent(getApplicationContext(), LoginActivity.class);
                }
                startActivity(homeIntent);
                overridePendingTransition(R.anim.open_next, R.anim.close_main);
            }
        }
    }

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView()
                    .setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}
