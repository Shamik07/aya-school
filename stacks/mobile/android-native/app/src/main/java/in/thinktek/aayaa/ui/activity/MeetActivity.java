package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;

import android.os.Bundle;

import androidx.fragment.app.FragmentActivity;

import in.thinktek.aayaa.tools.conference.AyaConferenceAdapter;
import timber.log.Timber;

public class MeetActivity extends FragmentActivity {

    public static final String TAG = MeetActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Timber.tag(TAG).d("onCreate");
        String room = getIntent().getStringExtra("room");
        AyaConferenceAdapter.launchConference(this, room != null ? room : "TestLecture", USER_NAME);
        finish();
    }
}
