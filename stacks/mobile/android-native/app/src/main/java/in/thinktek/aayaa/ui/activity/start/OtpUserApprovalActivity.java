package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.OTP_VERIFIED;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USERS_UPDATE_USER_PHONE_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.auth.FirebaseUser;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.MainKidsActivity;

public class OtpUserApprovalActivity extends AppCompatActivity {

    String otpVerifyType, otpVerifyTypeImageLink;
    ImageView imageViewUpdateBackground;
    Button buttonUpdateNow, buttonUpdateLater;
    LinearLayout linearLayoutButtons;
    String nextActivity;
    TextView textViewUpdateTitle,textViewUpdateDescription;
    int isJunior = 0;

    private final String TAG = OtpUserApprovalActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_user_approval);

        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        otpVerifyType = getIntent().getStringExtra("otp_verify_type");
        otpVerifyTypeImageLink = "http://13.232.72.105/Aayaa/app/images/app_elements/backgrounds/background_otp_verification.jpg";
        // https://i.pinimg.com/originals/50/68/49/506849446e4e83a057a79d5d5d34d216.jpg
        nextActivity = getIntent().getStringExtra("next_activity");
        isJunior = getIntent().getIntExtra("is_junior",0);

        imageViewUpdateBackground = (ImageView) findViewById(R.id.image_view_update_background);
        buttonUpdateNow = (Button) findViewById(R.id.button_update_now);
        buttonUpdateNow.setTypeface(AppConstants.mTypefaceHeading);
        buttonUpdateLater = (Button) findViewById(R.id.button_update_later);
        buttonUpdateLater.setTypeface(AppConstants.mTypefaceHeading);
        linearLayoutButtons = (LinearLayout) findViewById(R.id.linear_layout_buttons);

        textViewUpdateTitle = (TextView) findViewById(R.id.text_view_otp_title);
        textViewUpdateTitle.setTypeface(AppConstants.mTypefaceHeading);

        textViewUpdateDescription = (TextView) findViewById(R.id.text_view_otp_description);
        textViewUpdateDescription.setTypeface(AppConstants.mTypefaceSubHeading);

        if (otpVerifyTypeImageLink != null) {
            if (otpVerifyTypeImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(otpVerifyTypeImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.img_login_background)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .fitCenter())
                        .into(imageViewUpdateBackground);
                imageViewUpdateBackground.setLayoutParams(new RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(otpVerifyTypeImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.img_login_background)
                                .fitCenter())
                        .into(imageViewUpdateBackground);
                imageViewUpdateBackground.setLayoutParams(new RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewUpdateBackground.getContext()).clear(
                    imageViewUpdateBackground.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewUpdateBackground.setImageResource(R.drawable.img_login_background);
        }

        if (otpVerifyType.equalsIgnoreCase("compulsory")) {
            buttonUpdateNow.setVisibility(View.VISIBLE);
            buttonUpdateLater.setVisibility(View.GONE);
            linearLayoutButtons.setWeightSum(1);
            Log.d(TAG, "otpVerifyType is: " + otpVerifyType);
        } else if (otpVerifyType.equalsIgnoreCase("optional")) {
            buttonUpdateNow.setVisibility(View.VISIBLE);
            buttonUpdateLater.setVisibility(View.VISIBLE);
            linearLayoutButtons.setWeightSum(2);
            Log.d(TAG, "otpVerifyType is: " + otpVerifyType);
        }

        buttonUpdateNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentShamik = new Intent(v.getContext(), OtpActivity.class);
                startActivity(intentShamik);
                Log.d(TAG, "buttonUpdateNow clicked");
            }
        });

        buttonUpdateLater.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (nextActivity) {
                    case "self": {
                        Log.d(TAG, "buttonTest clicked and otpVerifyType " + otpVerifyType);
                        finish();
                    }break;

                    case "mainactivity": {
                        Log.d(TAG, "MainActivity is "+isJunior);
                        Log.d(TAG, "buttonTest clicked and otpVerifyType " + otpVerifyType);
                        Intent intentShamik = new Intent(v.getContext(), MainActivity.class);
                        startActivity(intentShamik);
                        finish();
                    }break;

                    case "mainkidsactivity": {
                        Log.d(TAG, "MainKidsActivity is "+isJunior);
                        Log.d(TAG, "buttonTest clicked and otpVerifyType " + otpVerifyType);
                        Intent intentShamik = new Intent(v.getContext(), MainKidsActivity.class);
                        startActivity(intentShamik);
                        finish();
                    }break;

                    case "result": {
                        Intent intent = new Intent();
                        setResult(RESULT_OK,intent);
                        finish();
                    }break;

                    default: {
                        Log.d(TAG, "buttonTest clicked and otpVerifyType " + otpVerifyType);
                        finish();
                    }
                    break;
                }

            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "in onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "in onStop");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "in onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume OtpUserApprovalActivity");
        if (OTP_VERIFIED) {
            buttonUpdateNow.setVisibility(View.GONE);
            buttonUpdateLater.setVisibility(View.VISIBLE);
            buttonUpdateLater.setText("Proceed");
            linearLayoutButtons.setWeightSum(1);

            textViewUpdateTitle.setText("Thank You !");
            textViewUpdateDescription.setText("You're phone number has been verified");

            FirebaseUser currentFirebaseUser = FirebaseServiceAdapter.getCurrentUser(this);
            if (currentFirebaseUser != null) {
                final String phoneNumber = currentFirebaseUser.getPhoneNumber();
                Log.d(TAG, "phoneNumber is "+phoneNumber);

                String url = URL_API + USERS_UPDATE_USER_PHONE_NUMBER;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response USERS_UPDATE_USER_PHONE_NUMBER " + response);
                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error,result;
                            String errorMessage;
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if(error){
                                    Log.d(TAG, "response is "+errorMessage);
                                }else{
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        Log.d(TAG, "response is done !");
                                    }else{
                                        Log.d(TAG, "response is "+errorMessage);
                                    }
                                }
                            }else{
                                Log.d(TAG, "response is empty");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse USERS_UPDATE_USER_PHONE_NUMBER " + error.toString());
                            error.printStackTrace();
                            finish();
                        }
                    }) {

                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> params = new HashMap<String, String>();
                            params.put("user_id", USER_ID);
                            params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                            params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                            params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                            params.put("public_api_token", PUBLIC_API_TOKEN);
                            params.put("is_prime", IS_PRIME_STRING);
                            params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                            params.put("school_id", String.valueOf(SCHOOL_ID));

                            Log.d(TAG, "user_id " + USER_ID);
                            Log.d(TAG, "user_prime_id " + USER_PRIME_ID);
                            Log.d(TAG, "user_account_id " + USER_ACCOUNT_ID);
                            Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                            Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                            Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                            Log.d(TAG, "is_compressed " + IS_COMPRESSED);
                            Log.d(TAG, "school_id " + SCHOOL_ID);

                            params.put("phone_number", phoneNumber);
                            Log.d(TAG, "phone_number " + phoneNumber);
                            return params;
                        }
                    };

                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Log.d(TAG, "getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_20_SECONDS;
                        }

                        @Override
                        public int getCurrentRetryCount() {
                            Log.d(TAG, "getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }

                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Log.d(TAG, "retry called");
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + VOLLEY_CONNECTION_ATTEMPT_NUMBER);
                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                /* Restart app maybe */
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response USERS_UPDATE_USER_PHONE_NUMBER " + response);
                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error,result;
                            String errorMessage;
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if(error){
                                    Log.d(TAG, "response is "+errorMessage);
                                }else{
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        Log.d(TAG, "response is done !");
                                    }else{
                                        Log.d(TAG, "response is "+errorMessage);
                                    }
                                }
                            }else{
                                Log.d(TAG, "response is empty");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse USERS_UPDATE_USER_PHONE_NUMBER " + error.toString());
                            error.printStackTrace();
                            finish();
                        }
                    }) {

                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> params = new HashMap<String, String>();
                            params.put("user_id", USER_ID);
                            params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                            params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                            params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                            params.put("public_api_token", PUBLIC_API_TOKEN);
                            params.put("is_prime", IS_PRIME_STRING);
                            params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                            params.put("school_id", String.valueOf(SCHOOL_ID));

                            Log.d(TAG, "user_id " + USER_ID);
                            Log.d(TAG, "user_prime_id " + USER_PRIME_ID);
                            Log.d(TAG, "user_account_id " + USER_ACCOUNT_ID);
                            Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                            Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                            Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                            Log.d(TAG, "is_compressed " + IS_COMPRESSED);
                            Log.d(TAG, "school_id " + SCHOOL_ID);

                            params.put("phone_number", phoneNumber);
                            Log.d(TAG, "phone_number " + phoneNumber);
                            return params;
                        }
                    };

                    stringRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Log.d(TAG, "getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_20_SECONDS;
                        }

                        @Override
                        public int getCurrentRetryCount() {
                            Log.d(TAG, "getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }

                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Log.d(TAG, "retry called");
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + VOLLEY_CONNECTION_ATTEMPT_NUMBER);
                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                /* Restart app maybe */
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(this).addToRequestQueue(stringRequest);
                }
            }
        }
    }


}
