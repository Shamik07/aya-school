package in.thinktek.aayaa.ui.activity.createEditView.applications;

import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_RESUME;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FILE_SIZE_LIMIT;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.HAS_RESUME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class CreateEditApplicationResumeActivity extends AppCompatActivity {
    private static final String TAG = CreateEditApplicationResumeActivity.class.getSimpleName();
    private Toolbar toolbar;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SELECT_FILE = 1;
    private String generatedFilePath;
    boolean fileUploadResult = false, uploadingFile = false;
    private StorageReference storageReference;
    private ProgressDialog progressDialog;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private AppBarLayout appBarLayout;
    private TextView textViewActivityTitle;
    private CardView cardViewWebView;
    private WebView webView;
    private AlertDialog mAlertDialog;
    private Button buttonResume;
    private String type = "create", activityTitle;
    private Uri filePath;
    private FloatingActionButton fabDownload;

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

        setContentView(R.layout.activity_create_edit_application_resume);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        storageReference = FirebaseServiceAdapter.getStorageReference(this);

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        cardViewWebView = findViewById(R.id.card_view_web_view);
        webView = findViewById(R.id.web_view);

        buttonResume = findViewById(R.id.button_resume);

        fabDownload = findViewById(R.id.fab_button_1);
        fabDownload.setSize(FloatingActionButton.SIZE_MINI);
        fabDownload.hide();
        fabDownload.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        buttonResume.setTypeface(mTypefaceHeading);

        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            buttonResume.setText("Upload resume");
            activityTitle = "Upload your resume";
        } else {
            buttonResume.setText("Change resume");
            activityTitle = "Your resume";
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)),
                    PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        cardViewWebView.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        buttonResume.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadingFile = true;
                pickResumeFile();
            }
        });

        fabDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
                df.setTimeZone(TimeZone.getTimeZone("IST"));
                String filename = "aya_your_resume"+"_"+USER_ID+"_"+df.format(new Date())+".pdf";
                new downloadFile().execute(url, filename);*/

                /*DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
                String prefix = "aya_your_resume"+"_"+USER_ID+"_"+df.format(new Date());
                String suffix = ".pdf";
                FirebaseStorage storage = FirebaseStorage.getInstance();
                StorageReference httpsReference = storage.getReferenceFromUrl(RESUME_LINK);
                File localFile = null;
                try {
                    localFile = File.createTempFile(prefix, suffix);
                    httpsReference.getFile(localFile).addOnSuccessListener(new OnSuccessListener<FileDownloadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(FileDownloadTask.TaskSnapshot taskSnapshot) {
                            // Local temp file has been created
                            mListener.setSnackbar("Resume downloaded successfully !","confirm");
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception exception) {
                            // Handle any errors
                            mListener.setSnackbar("Resume downloaded failed !","alert");
                        }
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                }*/

                String url = RESUME_LINK; // "http://52.29.164.171/Aayaa/public/api/plan";
                Uri uri = Uri.parse(url);
                // create an intent builder
                CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
                // Begin customizing
                // set toolbar colors
                intentBuilder.enableUrlBarHiding();
                intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                // set start and exit animations
                intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right, android.R.anim.slide_in_left);
                intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                        android.R.anim.slide_out_right);

                // build custom tabs intent
                CustomTabsIntent customTabsIntent = intentBuilder.build();

                // launch the url
                customTabsIntent.launchUrl(view.getContext(), uri);
            }
        });

        setViews(this);
    }

    private void pickResumeFile() {
        /*"text/plain", "text/html", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "image/jpeg",
                "application/pdf", "image/png", "application/vnd.openxmlformats-officedocument.presentationml.presentation", "application/excel", "application/powerpoint",
                "application/vnd.ms-excel", "application/vnd.ms-powerpointtd", "application/msword",
                "application/xlsx", "application/odt", "application/docx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"*/


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            //intent.setType("application/msword;image/*;application/pdf");
            intent.setType("*/*");
            String[] mimetypes = {"application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/msword",
            "application/pdf"}; // ,"image/*" TODO Webview and Google docs view does not handle images
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                intent.putExtra(Intent.EXTRA_MIME_TYPES, mimetypes);
            }
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_resume)), REQUEST_SELECT_FILE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SELECT_FILE: {
                    Uri selectedUri = data.getData();
                    long size = 0;
                    if (selectedUri != null) {
                        String filename;
                        Cursor cursor = getContentResolver().query(selectedUri, null, null,
                                null, null);
                        if (cursor == null) { // Source is Dropbox or other similar local file path
                            filename = selectedUri.getPath();
                        } else {
                            cursor.moveToFirst();
                            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                            if (sizeIndex >= 0) { size = cursor.getLong(sizeIndex); }
                            int idx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                            filename = cursor.getString(idx);
                            cursor.close();
                        }

                        String extension = filename.substring(filename.lastIndexOf("."));
                        //String extension = filename.substring(filename.lastIndexOf(".") + 1);

                        Log.d(TAG, "File extension " + extension);
                        Log.d(TAG, "File size " + String.valueOf(size));

                        uploadFileToFirebase(data.getData(), this, extension, size);
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while uploading your resume. Please try again", "info");
                    }
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_FILE) {
                uploadingFile = false;
                setSnackbar("Failed to upload resume. Please try again !", "alert");
                setViews(this);
            }
        }
    }

    private void setViews(Context context) {
        if (HAS_RESUME > 0) {
            fabDownload.show();
            webView.setVisibility(View.VISIBLE);
            Log.i(TAG, "Opening Resume: " + RESUME_LINK);
            webView.getSettings().setJavaScriptEnabled(true);
            webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
            String url = null;
            try {
                url = URLEncoder.encode(RESUME_LINK, "utf-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            String path = GOOGLE_DOCS_URL_PATH + url;
            webView.loadUrl(path);
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    view.loadUrl(url);
                    return false;
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    if (progressDialog == null) {
                        progressDialog = new ProgressDialog(view.getContext());
                        progressDialog.setMessage("Loading...");
                        progressDialog.show();
                    }
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    try {
                        if(progressDialog != null){
                            if (progressDialog.isShowing()) {
                                progressDialog.dismiss();
                                progressDialog = null;
                            }
                        }
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                }

                @Override
                public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                    in.thinktek.aayaa.tools.WebViewSecurityHelper.handleSslError(view != null ? view.getContext() : null, handler);
                }
            });
        } else {
            fabDownload.hide();
            webView.setVisibility(View.GONE);
        }
    }

    private void uploadFileToFirebase(Uri data, final Context context, String extension, final long size) {
        filePath = data;
        Log.d(TAG, "File size is "+String.valueOf(size));
        Log.d(TAG, "File Path "+data.getPath());
        if (FILE_SIZE_LIMIT >= size) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone("IST"));
            String fileName = "aya_your_resume" + "_" + USER_ID + "_" + df.format(new Date()) + extension;

            if (filePath != null) {
                progressDialog = new ProgressDialog(CreateEditApplicationResumeActivity.this);
                progressDialog.setMessage("Uploading ....");
                if (type.equalsIgnoreCase("create")) {
                    progressDialog.setTitle("Uploading resume");
                } else {
                    progressDialog.setTitle("Uploading resume");
                }
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final StorageReference riversRef = storageReference.child("resume").child(USER_ID).child(fileName);//fileName
                riversRef.putFile(filePath)
                        .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                //calculating progress percentage
                                double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                progressDialog.setMessage("Uploading ...." + String.valueOf(Math.round(progress)) + " %");
                            }
                        })
                        .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                // Forward any exceptions
                                if (!task.isSuccessful()) {
                                    throw task.getException();
                                }
                                Log.d(TAG, "uploadFromUri: upload success");
                                // Request the public download URL
                                return riversRef.getDownloadUrl();
                            }
                        })
                        .addOnSuccessListener(new OnSuccessListener<Uri>() {
                            @Override
                            public void onSuccess(@NonNull Uri downloadUri) {
                                General.setFirebaseStorageSize(context,size);

                                //if the upload is successfull
                                //hiding the progress dialog
                                // progressDialog.dismiss();
                                // Get the public download URL
                                if(progressDialog != null){
                                    progressDialog.dismiss();
                                }

                                generatedFilePath = downloadUri.toString();
                                Log.d(TAG, "File path is " + generatedFilePath);
                                Log.d(TAG, "Upload path ImageCropResultActivity " + generatedFilePath);
                                setSnackbar("Resume uploaded succesfuly !", "info");
                                boolean isOnline;
                                isOnline = General.isOnline();
                                if (isOnline) {
                                    progressDialog = new ProgressDialog(CreateEditApplicationResumeActivity.this);
                                    progressDialog.setMessage("Finish ....");
                                    if (type.equalsIgnoreCase("create")) {
                                        progressDialog.setTitle("Uploading resume");
                                    } else {
                                        progressDialog.setTitle("Uploading resume");
                                    }
                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();

                                    String url = URL_API + VACANCY_RESUME_LINK;
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if (IS_COMPRESSED > 0) {
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                uploadingFile = false;
                                                Log.d(TAG, "Response VACANCY_RESUME_LINK " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error;
                                                String errorMessage;

                                                if (!response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();
                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                        fileUploadResult = false;
                                                    } else {
                                                        setSnackbar("Resume upload completed", "info");

                                                        fileUploadResult = true;

                                                        progressDialog.dismiss();

                                                        if(HAS_RESUME > 0){
                                                            HAS_RESUME = 1;
                                                            CANDIDATE_HAS_RESUME = 1;
                                                            if(RESUME_LINK.equalsIgnoreCase(generatedFilePath)){
                                                                RESUME_LINK = generatedFilePath;
                                                                CANDIDATE_RESUME_LINK = RESUME_LINK;
                                                            }else{
                                                                FirebaseStorage storage = FirebaseServiceAdapter.getStorageOrNull(CreateEditApplicationResumeActivity.this);
                                                                if (storage != null) {
                                                                    StorageReference httpsReference = storage.getReferenceFromUrl(RESUME_LINK);
                                                                    httpsReference.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                        @Override
                                                                        public void onSuccess(Void aVoid) {
                                                                            // File deleted successfully
                                                                            setSnackbar("Previous resume file has been deleted from our servers", "info");
                                                                        }
                                                                    }).addOnFailureListener(new OnFailureListener() {
                                                                        @Override
                                                                        public void onFailure(@NonNull Exception exception) {
                                                                            // Uh-oh, an error occurred!
                                                                        }
                                                                    });
                                                                }

                                                                RESUME_LINK = generatedFilePath;
                                                                CANDIDATE_RESUME_LINK = RESUME_LINK;
                                                            }
                                                        }else{
                                                            HAS_RESUME = 1;
                                                            RESUME_LINK = generatedFilePath;
                                                            CANDIDATE_HAS_RESUME = 1;
                                                            CANDIDATE_RESUME_LINK = RESUME_LINK;
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to upload resume. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    fileUploadResult = false;
                                                }

                                                setViews(context);
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                uploadingFile = false;
                                                setSnackbar("Unable to upload resume. Please try again", "alert");
                                                progressDialog.dismiss();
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

                                                params.put("job_profile_id", String.valueOf(JOB_PROFILE_ID));
                                                params.put("resume_link", generatedFilePath);

                                                Log.d(TAG, "job_profile_id " + String.valueOf(JOB_PROFILE_ID));
                                                Log.d(TAG, "resume_link " + generatedFilePath);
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
                                    }else{
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                uploadingFile = false;
                                                Log.d(TAG, "Response VACANCY_RESUME_LINK " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error;
                                                String errorMessage;

                                                if (!response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();
                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                        fileUploadResult = false;
                                                    } else {
                                                        setSnackbar("Resume upload completed", "info");

                                                        fileUploadResult = true;

                                                        progressDialog.dismiss();

                                                        if(HAS_RESUME > 0){
                                                            HAS_RESUME = 1;
                                                            CANDIDATE_HAS_RESUME = 1;
                                                            if(RESUME_LINK.equalsIgnoreCase(generatedFilePath)){
                                                                RESUME_LINK = generatedFilePath;
                                                                CANDIDATE_RESUME_LINK = RESUME_LINK;
                                                            }else{
                                                                FirebaseStorage storage = FirebaseServiceAdapter.getStorageOrNull(CreateEditApplicationResumeActivity.this);
                                                                if (storage != null) {
                                                                    StorageReference httpsReference = storage.getReferenceFromUrl(RESUME_LINK);
                                                                    httpsReference.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                        @Override
                                                                        public void onSuccess(Void aVoid) {
                                                                            // File deleted successfully
                                                                            setSnackbar("Previous resume file has been deleted from our servers", "info");
                                                                        }
                                                                    }).addOnFailureListener(new OnFailureListener() {
                                                                        @Override
                                                                        public void onFailure(@NonNull Exception exception) {
                                                                            // Uh-oh, an error occurred!
                                                                        }
                                                                    });
                                                                }

                                                                RESUME_LINK = generatedFilePath;
                                                                CANDIDATE_RESUME_LINK = RESUME_LINK;
                                                            }
                                                        }else{
                                                            HAS_RESUME = 1;
                                                            RESUME_LINK = generatedFilePath;
                                                            CANDIDATE_HAS_RESUME = 1;
                                                            CANDIDATE_RESUME_LINK = RESUME_LINK;
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to upload resume. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    fileUploadResult = false;
                                                }

                                                setViews(context);
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                uploadingFile = false;
                                                setSnackbar("Unable to upload resume. Please try again", "alert");
                                                progressDialog.dismiss();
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

                                                params.put("job_profile_id", String.valueOf(JOB_PROFILE_ID));
                                                params.put("resume_link", generatedFilePath);

                                                Log.d(TAG, "job_profile_id " + String.valueOf(JOB_PROFILE_ID));
                                                Log.d(TAG, "resume_link " + generatedFilePath);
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
                                } else {
                                    noInternetError();
                                }
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception exception) {
                                //if the upload is not successfull
                                //hiding the progress dialog
                                if(progressDialog != null){
                                    progressDialog.dismiss();
                                }

                                //and displaying error message
                                Toast.makeText(getApplicationContext(), exception.getMessage(), Toast.LENGTH_LONG).show();
                                setSnackbar("Opps something went wrong ! Please try again", "alert");
                                fileUploadResult = false;
                                uploadingFile = false;
                                setViews(context);
                            }
                        });
            }
        }else {
            setSnackbar("File size limit reached. Please select a file smaller that 100 mb.", "alert");
        }
    }

    private void startIntroAnimation() {
        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewActivityTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewActivityTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }
	
public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
        }
    }

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        /*MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_template, menu);*/
        return true;
    }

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

    /**
     * Requests given permission.
     * If the permission has been denied previously, a Dialog will prompt the user to grant the
     * permission, otherwise it is requested directly.
     */
    protected void requestPermission(final String permission, String rationale, final int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            showAlertDialog(getString(R.string.permission_title_rationale), rationale,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(CreateEditApplicationResumeActivity.this,
                                    new String[]{permission}, requestCode);
                        }
                    }, getString(R.string.label_ok), null, getString(R.string.label_cancel));
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
        }
    }

    /**
     * This method shows dialog with given title & message.
     * Also there is an option to pass onClickListener for positive & negative button.
     *
     * @param title                         - dialog title
     * @param message                       - dialog message
     * @param onPositiveButtonClickListener - listener for positive button
     * @param positiveText                  - positive button text
     * @param onNegativeButtonClickListener - listener for negative button
     * @param negativeText                  - negative button text
     */
    protected void showAlertDialog(@Nullable String title, @Nullable String message,
                                   @Nullable DialogInterface.OnClickListener onPositiveButtonClickListener,
                                   @NonNull String positiveText,
                                   @Nullable DialogInterface.OnClickListener onNegativeButtonClickListener,
                                   @NonNull String negativeText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton(positiveText, onPositiveButtonClickListener);
        builder.setNegativeButton(negativeText, onNegativeButtonClickListener);
        mAlertDialog = builder.show();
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

    @Override
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }


}
