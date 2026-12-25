package in.thinktek.aayaa.ui.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

/**
 * Fallback video fragment after retiring legacy YouTubeAndroidPlayerApi.jar.
 */
public class VideoFragment extends Fragment {

    private String videoId;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public String getVideoId() {
        return videoId;
    }

    public void backnormal() {
        // Legacy fullscreen exit hook (no-op without YouTubeAndroidPlayerApi).
    }
}
