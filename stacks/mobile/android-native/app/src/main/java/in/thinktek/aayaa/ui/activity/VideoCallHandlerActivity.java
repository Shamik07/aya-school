package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import in.thinktek.aayaa.tools.conference.AyaConferenceAdapter;
import timber.log.Timber;

public class VideoCallHandlerActivity extends AppCompatActivity {

    public static final String TAG = VideoCallHandlerActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Timber.tag(TAG).d("onCreate");
        AyaConferenceAdapter.launchConference(this, "TestLecture", USER_NAME);
        finish();
    }
}
