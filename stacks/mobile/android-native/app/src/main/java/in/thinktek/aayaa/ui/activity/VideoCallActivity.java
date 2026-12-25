package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.conference.AyaConferenceAdapter;
import timber.log.Timber;

public class VideoCallActivity extends AppCompatActivity {

    public static final String TAG = VideoCallActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_call);

        String room = getIntent().getStringExtra("room");
        String displayName = USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")
                ? "Lecturer - " + USER_NAME
                : USER_NAME;

        Timber.tag(TAG).d("Launching conference room=%s", room);
        AyaConferenceAdapter.launchConference(this, room, displayName);
        finish();
    }
}
