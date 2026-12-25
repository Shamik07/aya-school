package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import in.thinktek.aayaa.R;

public class YoutubeVideoActivity extends AppCompatActivity {

    public static final String TAG = YoutubeVideoActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.FullscreenTheme);
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);

        setContentView(R.layout.activity_youtube_video);
        String videoId = getIntent().getStringExtra("video_id");
        TextView messageView = findViewById(R.id.youtube_video_fallback_message);
        if (videoId != null && !videoId.trim().isEmpty()) {
            Uri uri = Uri.parse("https://www.youtube.com/watch?v=" + Uri.encode(videoId.trim()));
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, uri);
            if (viewIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(viewIntent);
                finish();
                return;
            }
            if (messageView != null) {
                messageView.setText("Video link: " + uri);
            }
        } else {
            Toast.makeText(this, "No video specified.", Toast.LENGTH_SHORT).show();
        }
    }
}
