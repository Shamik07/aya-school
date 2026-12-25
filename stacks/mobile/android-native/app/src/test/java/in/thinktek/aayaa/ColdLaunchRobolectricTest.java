package in.thinktek.aayaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.conference.AyaConferenceAdapter;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import in.thinktek.aayaa.ui.activity.start.SplashActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = MyApplication.class)
public class ColdLaunchRobolectricTest {

    @Test
    public void coldLaunch_succeedsWithoutFirebaseOrPlayServices() {
        assertNotNull(MyApplication.getInstance());
        assertNotNull(MyApplication.getAppContext());
        assertFalse(FirebaseRealtimeAdapter.isEnabled());
        assertFalse(AppConstants.URL_API_V1.isEmpty());

        SplashActivity activity = Robolectric.buildActivity(SplashActivity.class)
                .create()
                .start()
                .resume()
                .get();

        assertNotNull(activity);
        assertFalse("SplashActivity must not abort when Play Services/Firebase are absent",
                activity.isFinishing());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager =
                    (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
            assertNotNull(manager);
            assertTrue(manager.getNotificationChannels().size() >= 7);
        }
    }

    @Test
    public void conferenceAdapter_buildsAndEncodesMeetingUrls() {
        assertEquals("", AyaConferenceAdapter.buildMeetingUrl("   ", "room-1"));
        assertEquals("https://meet.jit.si/",
                AyaConferenceAdapter.buildMeetingUrl("https://meet.jit.si///", "  "));
        assertEquals("https://meet.jit.si/Math%20Room%201",
                AyaConferenceAdapter.buildMeetingUrl("https://meet.jit.si/", "/Math Room 1"));
    }
}
