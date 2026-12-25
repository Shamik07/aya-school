package in.thinktek.aayaa.ui.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.thinktek.aayaa.R;

public class YoutubeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_youtube);
        String videoId = getIntent().getStringExtra("video_id");
        TextView messageView = findViewById(R.id.youtube_fallback_message);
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
