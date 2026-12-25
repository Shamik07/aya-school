package in.thinktek.aayaa.ui.activity;


import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FEES_COLLECT_PAYMENT_OF_FEE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class MakeFeePaymentActivity extends AppCompatActivity {
    private static final String TAG = MakeFeePaymentActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;

    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private ScrollView scrollView;

    CardView cardViewDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutGSTIN;
    EditText editTextGSTIN;
    TextInputLayout textInputLayoutReceiverUpiId;
    EditText editTextReceiverUpiId;
    TextInputLayout textInputLayoutAmount;
    EditText editTextAmount;
    LinearLayout linearLayoutManual;
    TextInputLayout textInputLayoutCollectedMethod;
    EditText editTextCollectedMethod;
    TextInputLayout textInputLayoutCollectedMethodDetails;
    EditText editTextCollectedMethodDetails;


    CardView cardViewPayNow;
    Button buttonPayNow;

    String activityTitle = "Make payment";
    String feeTitle = "";
    String receiverUpiId = "";
    String gstin = "";
    String collectedMethod = "", collectMethodDetails = "";
    double feeAmount = 0;
    int feeStudentId = 0;
    int lateFeeApplied = 0;
    int isManual = 0;

    final int UPI_PAYMENT = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr": {
                setTheme(R.style.FemaleStudentTheme);
            }
            break;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                setTheme(R.style.TeacherTheme);
            }
            break;
            case "GuardianTypeA":
            case "GuardianTypeB": {
                setTheme(R.style.GuardianTheme);
            }
            break;
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                setTheme(R.style.StaffTheme);
            }
            break;
            case "Principal": {
                setTheme(R.style.PrincipalTheme);
            }
            break;
            case "ExStudentMale": {
                setTheme(R.style.ExStudentMaleTheme);
            }
            break;
            case "ExStudentFemale": {
                setTheme(R.style.ExStudentFemaleTheme);
            }
            break;
            case "SchoolAdmin": {
                setTheme(R.style.SchoolAdmin);
            }
            break;
            case "Guest": {
                setTheme(R.style.GuestTheme);
            }
            break;
            case "Main": {
                setTheme(R.style.MainTheme);
            }
            break;
            case "Trustee": {
                setTheme(R.style.Trustee);
            }
            break;
            case "Restart": {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_make_payment);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        feeStudentId = getIntent().getIntExtra("fee_student_id", 0);
        feeTitle = getIntent().getStringExtra("fee_title");
        feeAmount = getIntent().getDoubleExtra("fee_amount", 0);
        receiverUpiId = getIntent().getStringExtra("receiver_upi_id");
        gstin = getIntent().getStringExtra("gstin");
        lateFeeApplied = getIntent().getIntExtra("late_fee_applied", 0);
        isManual = getIntent().getIntExtra("is_manual", 0);

        Log.d(TAG, "fee_student_id - " + feeStudentId);
        Log.d(TAG, "fee_title - " + feeTitle);
        Log.d(TAG, "fee_amount - " + feeAmount);
        Log.d(TAG, "receiver_upi_id - " + receiverUpiId);
        Log.d(TAG, "gstin - " + gstin);
        Log.d(TAG, "late_fee_applied - " + lateFeeApplied);
        Log.d(TAG, "is_manual - " + isManual);

        if (isManual > 0) {
            activityTitle = "Collect payment";
        } else {
            activityTitle = "Make payment";
        }

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewDetails = findViewById(R.id.card_view_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutGSTIN = findViewById(R.id.text_input_layout_gstin);
        editTextGSTIN = findViewById(R.id.edit_text_gstin);
        textInputLayoutReceiverUpiId = findViewById(R.id.text_input_layout_receiver_upi_id);
        editTextReceiverUpiId = findViewById(R.id.edit_text_receiver_upi_id);
        textInputLayoutAmount = findViewById(R.id.text_input_layout_amount);
        editTextAmount = findViewById(R.id.edit_text_amount);
        linearLayoutManual = findViewById(R.id.linear_layout_manual_collection);
        textInputLayoutCollectedMethod = findViewById(R.id.text_input_layout_collected_method);
        editTextCollectedMethod = findViewById(R.id.edit_text_collected_method);
        textInputLayoutCollectedMethodDetails = findViewById(R.id.text_input_layout_collected_details);
        editTextCollectedMethodDetails = findViewById(R.id.edit_text_collected_details);

        cardViewPayNow = findViewById(R.id.card_view_pay_now);
        buttonPayNow = findViewById(R.id.button_pay_now);

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textInputLayoutTitle.setTypeface(mTypefaceHeading);
        textInputLayoutTitle.setEnabled(false);
        editTextTitle.setEnabled(false);
        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Payment for");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Payment for");
        }

        textInputLayoutGSTIN.setTypeface(mTypefaceHeading);
        textInputLayoutGSTIN.setEnabled(false);
        editTextGSTIN.setEnabled(false);
        editTextGSTIN.setTypeface(mTypefaceSubHeading);
        editTextGSTIN.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGSTIN.setHint("");
            editTextGSTIN.setHint("GSTIN");
            editTextGSTIN.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGSTIN.setHint("");
            textInputLayoutGSTIN.setHint("GSTIN");
        }

        textInputLayoutReceiverUpiId.setTypeface(mTypefaceHeading);
        textInputLayoutReceiverUpiId.setEnabled(false);
        editTextReceiverUpiId.setEnabled(false);
        editTextReceiverUpiId.setTypeface(mTypefaceSubHeading);
        editTextReceiverUpiId.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutReceiverUpiId.setHint("");
            editTextReceiverUpiId.setHint("Receivers UPI id");
            editTextReceiverUpiId.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextReceiverUpiId.setHint("");
            textInputLayoutReceiverUpiId.setHint("Receivers UPI id");
        }

        textInputLayoutAmount.setTypeface(mTypefaceHeading);
        textInputLayoutAmount.setEnabled(false);
        editTextAmount.setEnabled(false);
        editTextAmount.setTypeface(mTypefaceSubHeading);
        editTextAmount.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmount.setHint("");
            editTextAmount.setHint("Amount");
            editTextAmount.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmount.setHint("");
            textInputLayoutAmount.setHint("Amount");
        }


        if (isManual > 0) {
            AnimationHelper.expand(linearLayoutManual);
        } else {
            AnimationHelper.collapse(linearLayoutManual);
        }

        textInputLayoutCollectedMethod.setCounterEnabled(true);
        textInputLayoutCollectedMethod.setErrorEnabled(true);
        textInputLayoutCollectedMethod.setCounterMaxLength(150);
        textInputLayoutCollectedMethod.setTypeface(mTypefaceHeading);
        textInputLayoutCollectedMethod.setEnabled(true);
        editTextCollectedMethod.setEnabled(true);
        editTextCollectedMethod.setTypeface(mTypefaceSubHeading);
        editTextCollectedMethod.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCollectedMethod.setHint("");
            editTextCollectedMethod.setHint("Collected Method");
            editTextCollectedMethod.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextCollectedMethod.setHint("");
            textInputLayoutCollectedMethod.setHint("Collected Method");
        }

        textInputLayoutCollectedMethodDetails.setCounterEnabled(true);
        textInputLayoutCollectedMethodDetails.setErrorEnabled(true);
        textInputLayoutCollectedMethodDetails.setCounterMaxLength(500);
        textInputLayoutCollectedMethodDetails.setTypeface(mTypefaceHeading);
        textInputLayoutCollectedMethodDetails.setEnabled(true);
        editTextCollectedMethodDetails.setEnabled(true);
        editTextCollectedMethodDetails.setTypeface(mTypefaceSubHeading);
        editTextCollectedMethodDetails.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCollectedMethodDetails.setHint("");
            editTextCollectedMethodDetails.setHint("Collected Method Details");
            editTextCollectedMethodDetails.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextCollectedMethodDetails.setHint("");
            textInputLayoutCollectedMethodDetails.setHint("Collected Method Details");
        }


        cardViewPayNow.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonPayNow.setTypeface(mTypefaceHeading);
        buttonPayNow.setText("PAY");
        buttonPayNow.setBackgroundColor(ContextCompat.getColor(buttonPayNow.getContext(),
                R.color.ColorButtonSelect));
        buttonPayNow.setTextColor(ContextCompat.getColor(buttonPayNow.getContext(),
                R.color.ColorWhite));
        buttonPayNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isManual > 0) {
                    if (editTextCollectedMethod.getText().length() > 150) {
                        setSnackbar("Collected method title has to be less than 150 characters", "alert");
                    } else if (editTextCollectedMethod.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Collected method title cannot be blank ", "alert");
                    } else if (editTextCollectedMethodDetails.getText().length() > 500) {
                        setSnackbar("Collected method cannot be more than 500 characters", "alert");
                    } else if (editTextCollectedMethodDetails.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Collected method cannot be blank ", "alert");
                    } else {
                        collectedMethod = editTextCollectedMethod.getText().toString();
                        collectMethodDetails = editTextCollectedMethodDetails.getText().toString();

                        manualTransaction(view.getContext());
                    }
                } else {
                    payUsingUpi(String.valueOf(feeAmount), receiverUpiId,
                            "Aya app", "Online payment for Aya app bill");
                }
            }
        });

        if (!feeTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(feeTitle);
        } else {
            /*Alert dialog*/
            somethingWentWrong(this);
        }

        if (feeAmount > 0) {
            editTextAmount.setText(String.valueOf(feeAmount) + " ₹");
        } else {
            /*Alert dialog*/
            somethingWentWrong(this);
        }

        if (receiverUpiId != null) {
            if (!receiverUpiId.equalsIgnoreCase("")) {
                editTextReceiverUpiId.setText(receiverUpiId);
            } else {
                /*Alert dialog*/
                somethingWentWrong(this);
            }
        }

        if (gstin != null) {
            if (!gstin.equalsIgnoreCase("")) {
                editTextGSTIN.setText(gstin);
            } else {
                /*Alert dialog*/
                somethingWentWrong(this);
            }
        }
    }

    void payUsingUpi(String amount, String upiId, String name, String note) {
        Uri uri = Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa", upiId)
                .appendQueryParameter("pn", name)
                .appendQueryParameter("tn", note)
                .appendQueryParameter("am", amount)
                .appendQueryParameter("cu", "INR")
                .build();


        Intent upiPayIntent = new Intent(Intent.ACTION_VIEW);
        upiPayIntent.setData(uri);

        // will always show a dialog to user to choose an app
        Intent chooser = Intent.createChooser(upiPayIntent, "Pay with");

        // check if intent resolves
        if (null != chooser.resolveActivity(getPackageManager())) {
            startActivityForResult(chooser, UPI_PAYMENT);
        } else {
            noUpiAppFound(MakeFeePaymentActivity.this);
        }
    }

    /**
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // this takes the user 'back', as if they pressed the left-facing triangle icon on the main android toolbar.
                // if this doesn't work as desired, another possibility is to call `finish()` here.
                this.onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        finish();
        super.onBackPressed();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case UPI_PAYMENT:
                if ((RESULT_OK == resultCode) || (resultCode == 11)) {
                    if (data != null) {
                        String trxt = data.getStringExtra("response");
                        Log.d("UPI", "onActivityResult: " + trxt);
                        ArrayList<String> dataList = new ArrayList<>();
                        dataList.add(trxt);
                        upiPaymentDataOperation(dataList);
                    } else {
                        Log.d("UPI", "onActivityResult: " + "Return data is null");
                        ArrayList<String> dataList = new ArrayList<>();
                        dataList.add("nothing");
                        upiPaymentDataOperation(dataList);
                    }
                } else {
                    Log.d("UPI", "onActivityResult: " + "Return data is null"); //when user simply back without payment
                    ArrayList<String> dataList = new ArrayList<>();
                    dataList.add("nothing");
                    upiPaymentDataOperation(dataList);
                }
                break;
        }
    }

    private void upiPaymentDataOperation(ArrayList<String> data) {
        if (isConnectionAvailable(MakeFeePaymentActivity.this)) {
            String str = data.get(0);
            Log.d("UPIPAY", "upiPaymentDataOperation: " + str);
            String paymentCancel = "";
            if (str == null) str = "discard";
            String status = "";
            String approvalRefNo = "";
            String response[] = str.split("&");
            for (int i = 0; i < response.length; i++) {
                String equalStr[] = response[i].split("=");
                if (equalStr.length >= 2) {
                    if (equalStr[0].toLowerCase().equals("Status".toLowerCase())) {
                        status = equalStr[1].toLowerCase();
                    } else if (equalStr[0].toLowerCase().equals("ApprovalRefNo".toLowerCase()) ||
                            equalStr[0].toLowerCase().equals("txnRef".toLowerCase())) {
                        approvalRefNo = equalStr[1];
                    }
                } else {
                    paymentCancel = "Payment cancelled by user.";
                }
            }

            if (status.equals("success")) {
                //Code to handle successful transaction here.
                transactionSuccessful(MakeFeePaymentActivity.this, approvalRefNo);
            } else if ("Payment cancelled by user.".equals(paymentCancel)) {
                transactionCancelledByUserError(MakeFeePaymentActivity.this);
            } else {
                transactionFailedError(MakeFeePaymentActivity.this);
            }
        } else {
            setSnackbar("Internet connection is not available. Please check your internet connection", "alert");
        }
    }

    public static boolean isConnectionAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo netInfo = connectivityManager.getActiveNetworkInfo();
            if (netInfo != null && netInfo.isConnected()
                    && netInfo.isConnectedOrConnecting()
                    && netInfo.isAvailable()) {
                return true;
            }
        }
        return false;
    }

    public void manualTransaction(Context context) {
        setSnackbar("Collecting student fee. Please wait !", "info");
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("processing ....");
        progressDialog.setTitle("Completing payment");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();
        String url = URL_API + FEES_COLLECT_PAYMENT_OF_FEE;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response FEES_COLLECT_PAYMENT_OF_FEE " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;

                    if (response != null && !response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            progressDialog.dismiss();
                        } else {
                            result = responseObjectModel.getResponse();
                            if (result) {
                                setSnackbar("Student fee collected !", "info");
                                progressDialog.dismiss();
                                finish();
                            } else {
                                setSnackbar(errorMessage, "alert");
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Unable to collect student fee. Please try again", "alert");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    setSnackbar("Unable to collect student fee. Please try again", "alert");
                    error.printStackTrace();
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
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("fee_student_id", String.valueOf(feeStudentId));
                    params.put("collected_method", collectedMethod);
                    params.put("collected_method_details", collectMethodDetails);
                    params.put("amount_paid", String.valueOf(feeAmount));
                    params.put("late_fee_applied", String.valueOf(lateFeeApplied));

                    Log.d(TAG, "fee_student_id " + String.valueOf(feeStudentId));
                    Log.d(TAG, "collected_method " + collectedMethod);
                    Log.d(TAG, "collected_method_details " + collectMethodDetails);
                    Log.d(TAG, "amount_paid " + String.valueOf(feeAmount));
                    Log.d(TAG, "late_fee_applied " + String.valueOf(lateFeeApplied));
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_10_SECONDS;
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response FEES_COLLECT_PAYMENT_OF_FEE " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;

                    if (response != null && !response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            progressDialog.dismiss();
                        } else {
                            result = responseObjectModel.getResponse();
                            if (result) {
                                setSnackbar("Student fee collected !", "info");
                                progressDialog.dismiss();
                                finish();
                            } else {
                                setSnackbar(errorMessage, "alert");
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Unable to collect student fee. Please try again", "alert");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    setSnackbar("Unable to collect student fee. Please try again", "alert");
                    error.printStackTrace();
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
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("fee_student_id", String.valueOf(feeStudentId));
                    params.put("collected_method", collectedMethod);
                    params.put("collected_method_details", collectMethodDetails);
                    params.put("amount_paid", String.valueOf(feeAmount));
                    params.put("late_fee_applied", String.valueOf(lateFeeApplied));

                    Log.d(TAG, "fee_student_id " + String.valueOf(feeStudentId));
                    Log.d(TAG, "collected_method " + collectedMethod);
                    Log.d(TAG, "collected_method_details " + collectMethodDetails);
                    Log.d(TAG, "amount_paid " + String.valueOf(feeAmount));
                    Log.d(TAG, "late_fee_applied " + String.valueOf(lateFeeApplied));
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_10_SECONDS;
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public void transactionSuccessful(final Context context, final String approvalRefNo) {
        setSnackbar("Payment successful !", "confirm");
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Completing process ....");
        progressDialog.setTitle("Completing");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();
        String url = URL_API + FEES_COLLECT_PAYMENT_OF_FEE;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response FEES_COLLECT_PAYMENT_OF_FEE " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    if (response != null && !response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();

                        if (error) {
                            setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                            transactionCompletedWithAyaError(context, approvalRefNo);
                            progressDialog.dismiss();
                        } else {
                            result = responseObjectModel.getResponse();
                            if (result) {
                                setSnackbar("Transaction completed !", "confirm");
                                progressDialog.dismiss();
                                finish();
                            } else {
                                setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                                transactionCompletedWithAyaError(context, approvalRefNo);
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                        transactionCompletedWithAyaError(context, approvalRefNo);
                        progressDialog.dismiss();
                        Log.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                    transactionCompletedWithAyaError(context, approvalRefNo);
                    progressDialog.dismiss();
                    error.printStackTrace();
                    Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("fee_student_id", String.valueOf(feeStudentId));
                    params.put("amount_paid", String.valueOf(feeAmount));
                    params.put("late_fee_applied", String.valueOf(lateFeeApplied));
                    params.put("collected_method", "online_upi");
                    params.put("collected_method_details", "gstin - " + gstin + ", upi - " + receiverUpiId);

                    Log.d(TAG, "fee_student_id " + String.valueOf(feeStudentId));
                    Log.d(TAG, "amount_paid " + String.valueOf(feeAmount));
                    Log.d(TAG, "late_fee_applied " + String.valueOf(lateFeeApplied));
                    Log.d(TAG, "collected_method " + "online_upi");
                    Log.d(TAG, "collected_method_details " + "gstin - " + gstin + ", upi - " + receiverUpiId);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response FEES_COLLECT_PAYMENT_OF_FEE " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    if (response != null && !response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();

                        if (error) {
                            setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                            transactionCompletedWithAyaError(context, approvalRefNo);
                            progressDialog.dismiss();
                        } else {
                            result = responseObjectModel.getResponse();
                            if (result) {
                                setSnackbar("Transaction completed !", "confirm");
                                progressDialog.dismiss();
                                finish();
                            } else {
                                setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                                transactionCompletedWithAyaError(context, approvalRefNo);
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                        transactionCompletedWithAyaError(context, approvalRefNo);
                        progressDialog.dismiss();
                        Log.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Transaction completed with some error on Aya's side. Please contact Aya account manager", "alert");
                    transactionCompletedWithAyaError(context, approvalRefNo);
                    progressDialog.dismiss();
                    error.printStackTrace();
                    Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("fee_student_id", String.valueOf(feeStudentId));
                    params.put("amount_paid", String.valueOf(feeAmount));
                    params.put("late_fee_applied", String.valueOf(lateFeeApplied));
                    params.put("collected_method", "online_upi");
                    params.put("collected_method_details", "gstin - " + gstin + ", upi - " + receiverUpiId);

                    Log.d(TAG, "fee_student_id " + String.valueOf(feeStudentId));
                    Log.d(TAG, "amount_paid " + String.valueOf(feeAmount));
                    Log.d(TAG, "late_fee_applied " + String.valueOf(lateFeeApplied));
                    Log.d(TAG, "collected_method " + "online_upi");
                    Log.d(TAG, "collected_method_details " + "gstin - " + gstin + ", upi - " + receiverUpiId);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public void transactionCancelledByUserError(Context context) {
        setSnackbar("Payment cancelled by user.", "info");

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context);
        builder.setTitle("Payment cancelled by user");
        builder.setMessage("We were unable to complete this transaction since it was canceled by you." +
                "\n\nWould you like to try to do the transaction again ?");
        builder.setPositiveButton("Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                        payUsingUpi(String.valueOf(feeAmount), receiverUpiId,
                                "Aya app", "Online payment for Aya app bill");
                    }
                });
        builder.setNegativeButton("No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                    }
                });
        builder.show();
    }

    public void transactionCompletedWithAyaError(Context context, String approvalRefNo) {
        buttonPayNow.setVisibility(GONE);
        setSnackbar("Transaction completed but Aya error encountered", "alert");
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context);
        builder.setTitle("Transaction completed but Aya error encountered");
        builder.setMessage("The transaction has been completed and the amount has been transferred from your account to our account." +
                "But we have received an Aya server error registering this transaction. We deeply apologise for this !" +
                "\n\nYour transaction reference number is " + approvalRefNo + "\n\nPlease note it down and get in touch with us, We'll clear this mistake");
        builder.setNeutralButton("Okay",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                    }
                });
        builder.show();
    }

    public void transactionFailedError(Context context) {
        setSnackbar("Transaction failed. Please try again", "alert");

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context);
        builder.setTitle("Transaction failed");
        builder.setMessage("We have received an error from the payment gateway while completing this transaction. Please try again." +
                "\n\nIf this problem persists please contact Aya account manager");
        builder.setNeutralButton("Okay",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                    }
                });
        builder.show();
    }

    public void somethingWentWrong(Context context) {
        setSnackbar("Something went wrong here", "warning");

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context);
        builder.setTitle("Something went wrong");
        builder.setMessage("Something went wrong here while we were trying to setup the payment process. Please try again." +
                "\n\nIf this problem persists please contact Aya account manager");
        builder.setNeutralButton("Okay",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                        finish();
                    }
                });
        builder.show();
    }

    public void noUpiAppFound(final Context context) {
        setSnackbar("No UPI enabled apps found", "warning");

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context);
        builder.setTitle("No UPI enabled apps found");
        builder.setMessage("We couldn't find any UIP enabled payment apps on your device. Please install an UPI enabled app and try again." +
                "\n\nWould like to install an UPI enabled right now ?");
        builder.setPositiveButton("BharatPe",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                        try {
                            context.startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("market://details?id=" + "com.bharatpe.app")));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            context.startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/apps/details?id=" + "com.bharatpe.app")));
                        }
                        finish();
                    }
                });
        builder.setNegativeButton("BHIM",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                        try {
                            context.startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("market://details?id=" + "in.org.npci.upiapp")));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            context.startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/apps/details?id=" + "in.org.npci.upiapp")));
                        }
                        finish();
                    }
                });
        builder.setNeutralButton("Later",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                    }
                });
        builder.show();
    }

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }
}

