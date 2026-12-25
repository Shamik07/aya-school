package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.util.Random;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;

public class CouldNotReachServerErrorActivity extends AppCompatActivity {
    private final String TAG = CouldNotReachServerErrorActivity.class.getSimpleName();

    Button buttonRetry, buttonCloseApp;
    TextView textViewErrorTitle,textViewErrorDescription;
    String errorImageLink = "https://media1.tenor.com/images/c0162742b84ae626ef608ee83e57a2ca/tenor.gif";
    ImageView imageViewGif;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_could_not_reach_server_error);
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        int random = new Random().nextInt((14 - 1) + 1) + 1;
        switch(random){
            case 1:{
                errorImageLink = "https://media1.tenor.com/images/c0162742b84ae626ef608ee83e57a2ca/tenor.gif";
            }break;

            case 2:{
                errorImageLink = "https://media1.tenor.com/images/a715713c152ec614ffa6572c1024b4b7/tenor.gif";
            }break;

            case 3:{
                errorImageLink = "https://media.tenor.com/images/8ec84f2c85821547ab3a2c1f829ee04b/tenor.gif";
            }break;

            case 4:{
                errorImageLink = "https://media.tenor.com/images/fbddcd21fd06010413eaf72e5642e35d/tenor.gif";
            }break;

            case 5:{
                errorImageLink = "https://media.tenor.com/images/45b7de55bd5a2141fd8058cc03924c47/tenor.gif";
            }break;

            case 6:{
                errorImageLink = "https://media.tenor.com/images/e3762587fcb017bcf740a59f49b4a94d/tenor.gif";
            }break;

            case 7:{
                errorImageLink = "https://media.tenor.com/images/6e43cb9d8161d477c675c876a2211950/tenor.gif";
            }break;

            case 8:{
                errorImageLink = "https://media.tenor.com/images/2e72a491612b6bac8771b0a83ca5d0bd/tenor.gif";
            }break;

            case 9:{
                errorImageLink = "https://media.tenor.com/images/7173a9dfee60b27cd3ef36f153f118e5/tenor.gif";
            }break;

            case 10:{
                errorImageLink = "https://media.tenor.com/images/0329660f240b72537c65be924942e5ae/tenor.gif";
            }break;

            case 11:{
                errorImageLink = "https://media.tenor.com/images/50d98e7ec2398b81fbc588bea3c3b52e/tenor.gif";
            }break;

            case 12:{
                errorImageLink = "https://media.tenor.com/images/21c7927187145ea4450297ef192ec5e5/tenor.gif";
            }break;

            case 13:{
                errorImageLink = "https://media.tenor.com/images/4c5cf3ae41e2a26f746bb01a8f050aa7/tenor.gif";
            }break;

            case 14:{
                errorImageLink = "https://media.tenor.com/images/eb8de3b61719866b0e302992a366e401/tenor.gif";
            }break;

            default:{
                errorImageLink = "https://thumbs.gfycat.com/AffectionateDimIberianlynx-small.gif";
            }break;
        }

        buttonRetry = findViewById(R.id.button_retry);
        buttonRetry.setTypeface(AppConstants.mTypefaceHeading);

        buttonCloseApp = findViewById(R.id.button_close);
        buttonCloseApp.setTypeface(AppConstants.mTypefaceHeading);

        textViewErrorTitle = findViewById(R.id.text_view_error_title);
        textViewErrorTitle.setTypeface(AppConstants.mTypefaceHeading);

        textViewErrorDescription = findViewById(R.id.text_view_error_description);
        textViewErrorDescription.setTypeface(AppConstants.mTypefaceSubHeading);

        imageViewGif = findViewById(R.id.image_view_gif);

        if (errorImageLink != null) {
            if (errorImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(errorImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.aayaa_notification_logo_white)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter()
                               // .centerCrop()
                                )
                        .into(imageViewGif);
                imageViewGif.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT));
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(errorImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.aayaa_notification_logo_white)
                                .fitCenter())
                        .into(imageViewGif);
                imageViewGif.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT));
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewGif.getContext()).clear(
                    imageViewGif.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewGif.setImageResource(R.drawable.ic_android_studio_grey_800_24dp);
        }

        buttonRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentLogin = new Intent(v.getContext(), LoginActivity.class);
                startActivity(intentLogin);
                Log.d(TAG, "buttonRetry clicked");
                finish();
            }
        });

        buttonCloseApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                Log.d(TAG, "buttonCloseApp clicked");
            }
        });
    }
}
