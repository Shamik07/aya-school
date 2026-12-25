package in.thinktek.aayaa.tools.conference;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.browser.customtabs.CustomTabsIntent;

import in.thinktek.aayaa.tools.AppConstants;
import timber.log.Timber;

/**
 * Isolates external video-conferencing behind a browser/CustomTabs adapter so
 * legacy unaligned native WebRTC/ReactNative .so binaries are not bundled.
 */
public final class AyaConferenceAdapter {

    private static final String TAG = "AyaConferenceAdapter";

    private AyaConferenceAdapter() {
    }

    @NonNull
    public static String buildMeetingUrl(@Nullable String serverUrl, @Nullable String roomName) {
        String base = AppConstants.normalizeServerBase(serverUrl);
        if (base.isEmpty()) {
            return "";
        }
        String sanitizedRoom = roomName == null ? "" : roomName.trim().replaceAll("^/+", "");
        if (sanitizedRoom.isEmpty()) {
            return base + "/";
        }
        return base + "/" + Uri.encode(sanitizedRoom);
    }

    public static boolean launchConference(
            @NonNull Context context,
            @Nullable String roomName,
            @Nullable String displayName) {
        String url = buildMeetingUrl(AppConstants.VIDEO_SERVER, roomName);
        if (url.isEmpty()) {
            Toast.makeText(context, "Video conferencing server is not configured.", Toast.LENGTH_SHORT).show();
            return false;
        }
        Uri uri = Uri.parse(url);
        try {
            CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder().build();
            customTabsIntent.launchUrl(context, uri);
            Timber.tag(TAG).i("Launched external conference %s for %s", url, displayName);
            return true;
        } catch (Throwable t) {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, uri);
            if (viewIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(viewIntent);
                return true;
            }
            Timber.tag(TAG).w(t, "No browser available for conference URL %s", url);
            Toast.makeText(context, "No browser available to open video conference.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
