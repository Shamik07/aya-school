package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.hanks.htextview.HTextView;
import com.hanks.htextview.HTextViewType;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;

public class AayaaSplashActivity extends AppCompatActivity {

    TextView textViewAppTagLine, textViewAppVersion;
    ImageView imageViewAppLogo;
    int initial = 0;
    Boolean loadNext = false;
    HTextView hTextViewAnimated;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        setContentView(R.layout.activity_aayaa_splash);

        imageViewAppLogo = (ImageView) findViewById(R.id.image_view_app_logo);
        textViewAppTagLine = (TextView) findViewById(R.id.text_view_app_tag_line);
        textViewAppTagLine.setTypeface(AppConstants.mTypefaceHeading);
        textViewAppVersion = (TextView) findViewById(R.id.text_view_app_version);
        textViewAppVersion.setTypeface(AppConstants.mTypefaceSubHeading);

        hTextViewAnimated = (HTextView) findViewById(R.id.h_text_view_animated);
        hTextViewAnimated.setTypeface(AppConstants.mTypefaceHeading);
        // be sure to set custom typeface before setting the animate type, otherwise the font may not be updated.
        hTextViewAnimated.setAnimateType(HTextViewType.EVAPORATE);

        // Create loading to wait for few second before displaying ActivityHome
        // new Loading().execute();
        setProgressValue();
    }

    /*
    // Asynctask class to process loading in background
    public class Loading extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {

            try {
                Thread.sleep(2000);
            }catch(InterruptedException ie){
                ie.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // When progress finished, open AayaaSplashActivity
            Intent homeIntent = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(homeIntent);
            overridePendingTransition(R.anim.open_next, R.anim.close_main);
            finish();
        }
    }
    */

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
            if (hasFocus) {
                getWindow().getDecorView()
                        .setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
        }
    }

    private void loadNextActivity() {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.open_next, R.anim.close_main);
            finish();
    }

    private void setProgressValue() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (loadNext) {
                    loadNextActivity();
                } else {
                    loadActivity();
                    setProgressValue();
                }
            }
        }, 500);

    }

    private void loadActivity() {
        switch (initial) {
            case 0:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_male_student);
                break;
            case 1:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_parent);
                hTextViewAnimated.animateText("An app for schools"); // animate
                break;
            case 2:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_female_student);
                break;
            case 3:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_teacher);
                hTextViewAnimated.animateText("An app for colleges"); // animate
                break;
            case 4:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_ex_student);
                break;
            case 5:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_guest);
                hTextViewAnimated.animateText("An app for institutes"); // animate
                break;
            case 6:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_principal);
                break;
            case 7:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_school_admin);
                hTextViewAnimated.animateText("An app for universities"); // animate
                break;
            case 8:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_staff);
                break;
            case 9:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_school_admin);
                break;
            case 10:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_trustee);
                break;
            case 11:
                initial += 1;
                imageViewAppLogo.setImageResource(R.mipmap.ic_app_main);
                hTextViewAnimated.animateText("An app for education"); // animate
                break;
            case 12:
                initial += 1;
                loadNext = true;
                break;
            default:
                loadNext = true;
                break;
        }
    }
}
